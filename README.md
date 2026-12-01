# Android Storage Toolkit

A planned Android library combining Java NIO-style file access with Android's Storage Access Framework. Implementation is on hold until the upstream licensing issue below is resolved.

## Upstream projects and credits

- [AndroidRetroFile](https://github.com/zhanghai/AndroidRetroFile), by [zhanghai](https://github.com/zhanghai) — backport of the `java.nio.file` API for Android. Upstream license: GNU GPL-2.0-only.
- [SimpleStorage](https://github.com/anggrayudi/SimpleStorage), by [Anggrayudi Hardiannico A.](https://github.com/anggrayudi) — Android Storage Access Framework library. Upstream license: Apache-2.0.

This project is not affiliated with or endorsed by either upstream project. No source code from either project is included in this repository yet.

## Licensing status

The upstream licenses cannot be combined into one derivative project as-is. The intended license for an integrated distribution is **GNU GPL-3.0-only**, because it is compatible with Apache-2.0; however, AndroidRetroFile is GPL-2.0-only. Written permission from its copyright holder to relicense the relevant code under GPL-3.0-only is required before incorporating or distributing it as part of the combined work. No project license is granted until that permission is obtained and the integration is legally cleared. Until then, do not treat this repository as licensed for reuse.