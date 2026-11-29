# Gradle bootstrap

This project pins Gradle 2.14.1 and its official distribution SHA-256 in
`gradle-wrapper.properties`. `gradlew` and `gradlew.bat` are small AETHERIS
bootstrap launchers: they download the exact official Gradle binary ZIP,
verify its published SHA-256, cache it under the Gradle user home, and invoke
that Gradle installation. They do not require a system Gradle installation.

These scripts are deliberately not represented as Gradle's standard Java
Wrapper: the standard `gradle-wrapper.jar` binary was not present in the
provided source bundle and could not be copied from the network in this
restricted build workspace. No placeholder or fabricated JAR is included.
The bootstrap is self-contained for the Gradle distribution download path and
fails closed if the checksum differs.
