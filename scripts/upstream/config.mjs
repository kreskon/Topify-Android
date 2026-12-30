// What differs between the two apps. The other files here are the same in both repositories.
export const UPSTREAM = 'SimoHypers/limusic-android';
/** Limusic's packages live under Topify's name here, as folders and in the schemas' file names. */
export const RENAME_PATH = (path) => path.replace(/com([./])simohypers\1limusic/g, 'com$1kreskon$1topify');
export const REQUIRED_WORKFLOWS = ['Checks'];
/** The files that hold the app's version, the first one read for it. */
export const MANIFESTS = ['gradle/libs.versions.toml'];
export const UPDATING = '';
/** What a beta is called in this app's versions: 1.2.0-rc.1. */
export const BETA_KIND = 'rc';
