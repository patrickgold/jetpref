import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.agp.library.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.vanniktech.maven.publish)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xname-based-destructuring=complete",
        )
    }

    android {
        namespace = "dev.patrickgold.jetpref.datastore.ui"
        compileSdk {
            val major = providers.gradleProperty("projectCompileSdk").map { it.toInt() }.get()
            val minor = providers.gradleProperty("projectCompileSdkMinor").map { it.toInt() }.get()
            version = release(major) { minorApiLevel = minor }
        }
        minSdk = providers.gradleProperty("projectMinSdk").map { it.toInt() }.get()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
            optIn.add("androidx.compose.material3.ExperimentalMaterial3ExpressiveApi")
        }

        withHostTest { }

        optimization {
            consumerKeepRules.publish = true
        }
    }

    sourceSets {
        androidMain {
            dependencies {
                implementation(libs.jetbrains.compose.material3)
                implementation(libs.jetbrains.compose.material.icons.extended)
                implementation(libs.jetbrains.compose.runtime)
                implementation(libs.jetbrains.compose.ui)
                implementation(libs.androidx.core.ktx)
                implementation(projects.datastoreModel)
                implementation(projects.materialUi)
            }
        }
    }
}

mavenPublishing {
    coordinates(
        groupId = providers.gradleProperty("projectGroupId").get(),
        artifactId = "jetpref-datastore-ui",
        version = providers.gradleProperty("projectVersion").get(),
    )
}
