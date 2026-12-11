# Releasing

## Automation

| Workflow                                          | Trigger                          | Result                                                                                                                                |
|---------------------------------------------------|----------------------------------|---------------------------------------------------------------------------------------------------------------------------------------|
| [`ci.yml`](../.github/workflows/ci.yml)           | Push to a branch or pull request | Runs tests, lint, debug and release builds; uploads reports and the debug APK                                                         |
| [`release.yml`](../.github/workflows/release.yml) | Push of a `v*` tag               | Builds and signs the release APK, verifies it, attests provenance, publishes a GitHub Release, and retains the R8 mapping for 90 days |

Release builds run tests and lint again because a tag can point at a commit that did
not pass branch CI. GitHub Actions are pinned to commit SHAs; Dependabot updates
those pins.

## Create a release

The procedure is deliberately manual; [`scripts/tag-release.sh`](../scripts/tag-release.sh)
only validates it and pushes the tag. In order:

1. Create and switch to a release branch named after the version:
  ```bash
  git switch -c release/v0.0.3
  ```
2. Bump [`version.properties`](../version.properties): `versionName` and
   `versionCode` (`major * 10000 + minor * 100 + patch`; minor and patch stay
   below 100).
3. Write the F-Droid changelog
   [`metadata/en-US/changelogs/<versionCode>.txt`](../metadata/en-US/changelogs/).
4. Commit and push the branch.
5. Run the script from the branch:
  ```bash
  ./scripts/tag-release.sh --dry-run   # validate only
  ./scripts/tag-release.sh            # create and push the tag
  ```

The script checks: the tree is clean, the branch is `release/vX.Y.Z` and pushed
(not just locally, and not behind the remote), `version.properties` actually
changed relative to `origin/main`, the branch name, `version.properties` and the
future tag all carry the same version, the version code is valid and larger than
the latest tag's, the tag does not exist yet, and the changelog is committed.
Then it pushes the annotated tag, which triggers `release.yml`.

6. Merge the release branch into `main` via a pull request:
  ```bash
  gh pr create --base main --head release/v0.0.3
  ```

A tag pushed any other way still fails in `release.yml`, which asserts the
tagged `version.properties` matches the tag:

```bash
git tag -a v1.0.0 -m "Release v1.0.0"  # fails in CI: version.properties still says the old version
git push origin v1.0.0
```

## F-Droid verification

After tagging, F-Droid's checkupdates bot automatically opens a merge
request in [fdroiddata](https://gitlab.com/fdroid/fdroiddata/-/merge_requests)
for the new version (usually within a few days), and its pipeline rebuilds
the tagged commit to verify it against the release APK. Track the MR via
the GitLab API:

```bash
curl -s "https://gitlab.com/api/v4/projects/fdroid%2Ffdroiddata/merge_requests?search=MinLauncher&state=opened" \
| jq '.[] | {iid, title, labels, web_url}'
```

## Reproducible build configuration

The release build follows the F-Droid [Reproducible Builds best
practices](https://f-droid.org/docs/Reproducible_Builds/) and anchors the
Gradle worker count as IzzyOnDroid
[recommends](https://izzyondroid.org/docs/reproducibleBuilds/DebugFailedRBs/):

- `org.gradle.workers.max=1` in `gradle.properties` limits Gradle to a
  single worker so build output cannot depend on the build machine's core
  count (Gradle worker execution only; R8's internal thread pools are
  unaffected — the F-Droid page's core-count advice targets those, not
  Gradle workers).
- `isShrinkResources = false` in the `release` build type disables the
  resource shrinker, whose output can differ between platforms.
- ArtProfile tasks are disabled so that `assets/dexopt/baseline.prof`
  and `baseline.profm` are not generated non-deterministically.
- Vector-to-PNG generation does not apply here: AGP only generates PNGs from
  vector drawables when minSdk is below 21, and this app's minSdk is 30, so
  no configuration is needed.

Disabled tasks are skipped, not undone: an incremental local build can still
package a stale `assets/dexopt/` from before the task was disabled, so build
any APK used for a reproducibility comparison with `./gradlew clean
assembleRelease`.

The trade-off of disabling the ArtProfile tasks is that the APK ships
without a startup baseline profile (a small cold-start regression for a
launcher app); a deterministic checked-in profile could restore that later
if needed.

## Signing setup

Create and safely back up a release keystore; losing it prevents updates to an
installed copy of the app.

```bash
keytool -genkeypair -v \
-keystore release.jks -storetype PKCS12 \
-alias minlauncher -keyalg RSA -keysize 4096 -validity 10950
```

Keep the keystore outside the repository. Add these repository secrets under
**Settings → Secrets and variables → Actions**:

| Secret              | Value                             |
|---------------------|-----------------------------------|
| `KEYSTORE_BASE64`   | Output of `base64 -i release.jks` |
| `KEYSTORE_PASSWORD` | Keystore password                 |
| `KEY_ALIAS`         | `minlauncher`                     |
| `KEY_PASSWORD`      | Key password                      |

Adding required reviewers to the `release` GitHub environment makes a tag push wait
for approval before publishing.

Each release also carries an F-Droid changelog:
[`metadata/en-US/changelogs/<versionCode>.txt`](../metadata/en-US/changelogs/).
F-Droid reads it from the tagged commit, so create and commit it *before* running
`tag-release.sh`; the script warns and asks for confirmation when it is missing.
