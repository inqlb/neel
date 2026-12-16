# F-Droid

`in.swsn.neel.yml` is Neel's build recipe for [fdroiddata](https://gitlab.com/fdroid/fdroiddata) (#120). F-Droid builds each release from its tag, checks the APK matches the one on GitHub Releases apart from the signature, then ships our signed APK. So installs from GitHub, Google Play and F-Droid update each other. The listing (descriptions, icon, screenshots, changelogs) comes from `fastlane/metadata/android/` in this repo.

## Submit it (once)

**Status:** the first MR ([!62302](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/62302)) was closed under F-Droid's 6-month rule. Resubmit from 2027-05-20 (#120); keep the recipe at the latest release until then.

1. Fork fdroiddata on GitLab and copy `in.swsn.neel.yml` to `metadata/in.swsn.neel.yml`.
2. Open a merge request with the "App inclusion" template.

## Each release

Nothing to do in fdroiddata: it finds a new `v*` tag, reads `appVersion` and `appVersionCode` from `androidApp/build.gradle.kts`, and adds a build for it. What keeps the builds matching:

- Write `appVersion` and `appVersionCode` out as plain values, and add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.
- Leave the release build free of anything that varies by machine or checkout: AGP's git details (`vcsInfo`) and the dependency block stay off.
- Keep Kotlin's `jvmTarget` pinned (`shared/build.gradle.kts`): otherwise it follows the JDK running the build, and F-Droid's (21) and CI's (17) give different APKs.

## Check a build locally

With Docker, from a clone of fdroiddata that has this recipe in `metadata/`:

```sh
docker run --rm --platform linux/amd64 -v "$PWD":/repo registry.gitlab.com/fdroid/fdroidserver:buildserver bash -c '
  apt-get update -qq && apt-get install -y -qq python3-venv && python3 -m venv /venv && /venv/bin/pip install -q fdroidserver
  cd /repo && printf "sdk_path: /opt/android-sdk\ngradle: /home/vagrant/gradlew-fdroid/gradlew-fdroid\n" > config.yml && chmod 600 config.yml
  mkdir -p build && git clone -q https://github.com/inqlb/neel.git build/in.swsn.neel   # fdroidserver 2.4.6 needs the clone first
  /venv/bin/fdroid lint in.swsn.neel && /venv/bin/fdroid build -v in.swsn.neel'
```

The image has the SDK but not fdroidserver, hence the install. The build ends by downloading the release APK from GitHub and checking it matches, so it fails until that release exists.
