# Yoder Volume

For an Atoto A5L head unit (Android 9):

- Replaces the system volume popup with a bar that slides over the top of the screen, with a line
  that can fill with the volume.
- Speed volume: turns the volume up with GPS speed. Yoder Launcher picks High, Mid, Low or Off
  (Audio > Sound); this app has the speeds of each.

It runs as the system (`android.uid.system`), signed with Android's public "platform" test key,
which this unit's firmware is built with. It will not install on a phone. Because that key is
public, only install APKs from this repository's releases.

## Releases

Every push to `main` builds, signs (`ci/sign.sh`) and publishes a release. Install the first one by
hand; after that use **Check for update** in the app. There are no signing secrets to set up.
