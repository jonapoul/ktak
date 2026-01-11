package org.gradle.kotlin.dsl

import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.provider.Provider
import kotlin.reflect.KProperty

internal operator fun VersionCatalog.get(alias: String): Provider<MinimalExternalModuleDependency> =
  findLibrary(alias).get()

operator fun <T> Provider<T>.getValue(receiver: Any?, property: KProperty<*>): T = get()
