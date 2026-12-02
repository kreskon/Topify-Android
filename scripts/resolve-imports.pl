#!/usr/bin/perl
# Finishes a cherry-pick whose only conflicts are in import blocks. scripts/upstream-sync.sh runs it.
# Usage: perl scripts/resolve-imports.pl <path to rebrand.pl> <file>...
# The files must hold diff3-style conflict markers (merge.conflictStyle=diff3).
#
# Why: a pick is rebranded only after it applies, so an upstream fix that adds one import next to
# imports Topify renamed (com.simohypers.limusic -> com.kreskon.topify) conflicts on the import
# block alone, and the fix used to wait in the tracking issue for a person to add one line.
#
# Each hunk becomes a three-way merge of import lines, upstream's sides rebranded first: ours,
# minus what upstream removed (base - theirs), plus what upstream added (theirs - base), the
# additions at the end of the block. An import Topify dropped stays dropped, unless upstream adds
# it anew; then the pull request's build says so.
#
# All or nothing: if a hunk in any file has a line that is neither an import nor blank, no file is
# written and it exits 1, so the pick is aborted and goes to the issue as before.
use strict;
use warnings;
use File::Spec;

my ($rebrand_pl, @files) = @ARGV;
die "usage: resolve-imports.pl <rebrand.pl> <file>...\n" unless defined $rebrand_pl && @files;
{
    local @ARGV = ();    # rebrand.pl acts on its arguments; with none it only defines rebrand()
    do File::Spec->rel2abs($rebrand_pl);    # `do` does not look in the current directory
    die "load $rebrand_pl: $@" if $@;
}
die "$rebrand_pl defines no rebrand()\n" unless defined &rebrand;

my $HUNK = qr/^<{7}(?: [^\n]*)?\n(.*?)^\|{7}(?: [^\n]*)?\n(.*?)^={7}\n(.*?)^>{7}(?: [^\n]*)?\n/ms;

sub lines_of { return split /\n/, $_[0] }
sub only_imports { return !grep { !/^\s*$/ && !/^import\s/ } @_ }

sub merge_hunk {
    my ($ours, $base, $theirs) = map { [lines_of($_)] } @_;
    my %base   = map { rebrand($_) => 1 } @$base;
    my @theirs = map { rebrand($_) } @$theirs;
    my %theirs = map { $_ => 1 } @theirs;
    my @out    = grep { !($base{$_} && !$theirs{$_}) } @$ours;
    my %have   = map { $_ => 1 } @out;
    my @added;
    for my $line (@theirs) {
        next if $line =~ /^\s*$/ || $base{$line} || $have{$line}++;
        push @added, $line;
    }
    my @removed = grep { $base{$_} && !$theirs{$_} } @$ours;
    return (join('', map { "$_\n" } @out, @added), \@added, \@removed);
}

my %result;
for my $file (@files) {
    open(my $in, '<:raw', $file) or die "read $file: $!";
    my $text = do { local $/; <$in> };
    close $in;
    my $crlf = $text =~ /\r\n/;
    $text =~ s/\r\n/\n/g if $crlf;

    my ($out, $hunks, @notes) = ('', 0);
    while ($text =~ $HUNK) {
        my ($pre, $ours, $base, $theirs, $post) = ($`, $1, $2, $3, $');
        if (!only_imports(lines_of($ours), lines_of($base), lines_of($theirs))) {
            my $at = 1 + (() = ($out . $pre) =~ /\n/g);
            print "$file: a conflict at line $at is not only imports\n";
            exit 1;
        }
        my ($merged, $added, $removed) = merge_hunk($ours, $base, $theirs);
        push @notes, map("+$_", @$added), map("-$_", @$removed);
        $out .= $pre . $merged;
        $text = $post;
        $hunks++;
    }
    $out .= $text;
    if (!$hunks || $out =~ /^(?:<{7}|\|{7}|={7}|>{7})(?: |$)/m) {
        print "$file: no diff3 conflict, or markers left over\n";
        exit 1;
    }
    $out =~ s/\n/\r\n/g if $crlf;
    $result{$file} = $out;
    print "$file: $hunks import conflict(s) merged", (@notes ? ": " . join(', ', @notes) : ''), "\n";
}

for my $file (@files) {
    open(my $fh, '>:raw', $file) or die "write $file: $!";
    print $fh $result{$file};
    close $fh;
}
