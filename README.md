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
- SAF does not require broad `READ_EXTERNAL_STORAGE`,
  `WRITE_EXTERNAL_STORAGE`, or `MANAGE_EXTERNAL_STORAGE` permissions. The system
  picker grants access to the folder the user selects; persist that URI grant
  when continued access is required.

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

## Demo app

The `:demo` module is a small Android app showing the library's SAF workflow.
Run it on a device or emulator with:

```shell
./gradlew :demo:installDebug
```

In the app, select a folder and try listing its contents, creating and reading a
sample text file, copying it, renaming the copy, and deleting the active demo
file. Storage operations run against the folder you choose; the delete action
only targets the active file created or copied by the demo.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).

## Release AAR

To build a release AAR in GitHub, manually run **Build and publish AAR** from
the Actions tab using the `main` branch. The workflow performs a clean release
build and uploads `android-storage-toolkit.aar` as a GitHub Actions artifact.
Download it from the completed workflow run; artifacts are retained for three
days. The workflow does not run automatically on pushes and does not commit the
AAR to the repository.

To build locally, use JDK 17 and Android SDK platform 35 with build-tools 35.0.0:

```shell
./gradlew clean :library:assembleRelease
```

The generated file is
`library/build/outputs/aar/library-release.aar` (on Windows, run
`gradlew.bat clean :library:assembleRelease`).

## Inspiration and attribution

- [zhanghai/AndroidRetroFile](https://github.com/zhanghai/AndroidRetroFile)
- [anggrayudi/SimpleStorage](https://github.com/anggrayudi/SimpleStorage)

These projects inspired the general problem area. They are not affiliated with
this project, have not endorsed it, and no source code or documentation from
them is included here.
