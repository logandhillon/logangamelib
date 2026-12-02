# logangamelib

logangamelib (LGL) is a powerful Java game engine and API, interacting with popular frameworks such as JavaFX and LWJGL.

The API package contains the base of the engine, and the JavaFX package contains API implementation to interact with the
JavaFX render and lifecycle pipelines.

## Usage

logangamelib can be added as a Java dependency from both [Maven Central](https://mvnrepository.com/repos/central)
and [JitPack](https://jitpack.io/#logandhillon/logangamelib).

For main releases, use Maven Central.

```groovy
// build.gradle
dependencies {
    implementation('com.logandhillon:logangamelib:<version>') // logangamelib API
    implementation('com.logandhillon:logangamelib-javafx:<version>') // logangamelib JavaFX backend
}
```

Pre-releases are only available on JitPack.

```groovy
// settings.gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

```groovy
// build.gradle
dependencies {
    implementation('com.github.logandhillon.logangamelib:logangamelib:<version>') // logangamelib API
    implementation('com.github.logandhillon.logangamelib:logangamelib-javafx:<version>') // JavaFX backend
}
```

## License

logangamelib and it's derivatives are licensed under GNU GPL v3.0. See the [license](LICENSE) file for more.
<one line to give the program's name and a brief idea of what it does.>

&copy; 2025-2026 [Logan Dhillon](logandhillon.com).
