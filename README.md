# Android Storage Toolkit

Android Storage Toolkit is an original Kotlin library for working with Android
Storage Access Framework (SAF) documents and Java NIO-style file operations.
It is built independently and does not reuse source code from other projects.

## Features

- Open persistent SAF tree permissions.
- Enumerate children and look up documents by name.
- Create files and directories.
- Read and write text or byte streams.
- Copy files, rename documents, and delete documents.
- Minimize provider-specific assumptions by exposing Android `Uri` values.

## Requirements

- Android API 21 or newer for SAF document APIs.
- AndroidX is not required.
- The host app should request user-selected storage access and persist permission
  grants when continued access is required.

## Usage

```kotlin
val toolkit = StorageToolkit(context)

// Call SAF after a user has selected a tree.
toolkit.takePersistablePermission(uri)

val notes = toolkit.createFile(
    parent = uri,
    mimeType = "text/plain",
    displayName = "notes.txt",
)

toolkit.writeText(notes, "Hello")
println(toolkit.readText(notes))
```

SAF provider behavior varies. In particular, providers may not support moving
documents across trees, preserve exact timestamps, report accurate sizes, or
accept every MIME type.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).

## Release AAR

The GitHub Actions workflow builds a clean release AAR on every push to `main`
and can also be started manually. It commits the output to
[`dist/android-storage-toolkit.aar`](dist/android-storage-toolkit.aar) on `main`
when the binary changes. The workflow requires repository Actions permissions
to allow read and write access to contents; branch protection must allow the
workflow token to push.

## Inspiration and attribution

- [zhanghai/AndroidRetroFile](https://github.com/zhanghai/AndroidRetroFile)
- [anggrayudi/SimpleStorage](https://github.com/anggrayudi/SimpleStorage)

These projects inspired the general problem area. They are not affiliated with
this project, have not endorsed it, and no source code or documentation from
them is included here.
