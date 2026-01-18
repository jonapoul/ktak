package ktak.gradle

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

fun Project.javaString(): Provider<String> = stringProperty("ktak.javaVersion")

fun Project.javaInt(): Provider<Int> = intProperty("ktak.javaVersion")

fun Project.javaVersion(): Provider<JavaVersion> = javaInt().map(JavaVersion::toVersion)

fun Project.jvmTarget(): Provider<JvmTarget> = javaString().map(JvmTarget::fromTarget)

fun Project.stringProperty(key: String): Provider<String> = providers.gradleProperty(key)

fun Project.intProperty(key: String): Provider<Int> = stringProperty(key).map(String::toInt)
