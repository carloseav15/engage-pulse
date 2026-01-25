# KSP vs KAPT Explained

## What annotation processing is
Some libraries generate code at build time from annotations.

## What KAPT is
KAPT is Kotlin Annotation Processing Tool. It runs Java-style processors.

## What KSP is
KSP is Kotlin Symbol Processing. It is faster and Kotlin-native.

## Differences
- KSP is generally faster.
- KAPT uses Java stubs and is slower.

## Why modern projects prefer KSP
- Faster builds
- Better Kotlin support

## What this project uses
- Uses KAPT for Hilt and Room.
- See `app/build.gradle.kts`:
  - `alias(libs.plugins.kotlin.kapt)`
  - `kapt(libs.room.compiler)`
  - `kapt(libs.hilt.compiler)`

## How it affects Hilt/Room
- Hilt uses annotation processing to generate DI code.
- Room uses annotation processing to generate DAO implementations.

## Where configured
- `app/build.gradle.kts`
- Versions in `gradle/libs.versions.toml`
