#!/usr/bin/perl
# Rebrand Limusic -> Topify in place. Usage: perl scripts/rebrand.pl <file>...
# Also turns a path into Topify's with --path: perl scripts/rebrand.pl --path <path>
# External services owned by the original project (domains, Weblate) are protected so they keep
# pointing at what actually exists. Upstream picks (scripts/upstream-sync.sh) go through this too.
use strict;
use warnings;

sub rebrand {
    my ($s) = @_;
    my @keep;
    my $protect = sub { push @keep, $_[0]; "\x00KEEP" . $#keep . "\x00" };

    # 1. domains of the original project's infrastructure
    $s =~ s{((?:sync|lyrics)\.limusic\.app)}{$protect->($1)}ge;
    $s =~ s{(limusic\.app)}{$protect->($1)}ge;
    # 2. third-party projects that keep their names
    $s =~ s{(weblate\.org/[\w/-]*limusic)}{$protect->($1)}ge;
    #    Topify's credit to the original project (utils/TopifyCredits.kt). Files that came from
    #    upstream refer to it (SettingScreen.kt, CreditScreen.kt), so a pick that touches one
    #    brings these names through here, and renamed they no longer compile.
    $s =~ s{(TopifyCredits\.LIMUSIC\w*)}{$protect->($1)}ge;
    # 3. our repos and identifiers
    $s =~ s{com([./])simohypers([./])limusic}{com$1kreskon$2topify}g;
    $s =~ s{com\.limusic\.android}{com.kreskon.topify}g;
    $s =~ s{SimoHypers/limusic-android}{kreskon/Topify-Android}gi;
    $s =~ s{SimoHypers/limusic}{kreskon/Topify}gi;
    # 4. the name itself
    $s =~ s{LIMUSIC}{TOPIFY}g;
    $s =~ s{Limusic}{Topify}g;
    $s =~ s{limusic}{topify}g;
    # 5. restore protected spans
    $s =~ s{\x00KEEP(\d+)\x00}{$keep[$1]}g;
    return $s;
}

if (@ARGV && $ARGV[0] eq '--path') {
    print rebrand($ARGV[1]), "\n";
    exit 0;
}

for my $file (@ARGV) {
    open(my $in, '<:raw', $file) or die "read $file: $!";
    local $/;
    my $s = <$in>;
    close $in;
    my $new = rebrand($s);
    next if $new eq $s;
    open(my $out, '>:raw', $file) or die "write $file: $!";
    print $out $new;
    close $out;
}
