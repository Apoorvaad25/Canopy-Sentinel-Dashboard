plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.erc.canopysentinalg"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.erc.canopysentinalg"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    sourceSets {
        getByName("main") {
            java.srcDirs("src/main/java")
        }
    }

    configurations.all {
        resolutionStrategy {
            // Force specific versions to resolve conflicts
            force("androidx.annotation:annotation:1.7.1")
            force("androidx.annotation:annotation-experimental:1.3.1")
            force("androidx.activity:activity:1.8.2")
            // Exclude problematic transitive dependencies
            exclude(group = "androidx.annotation", module = "annotation-experimental")
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
        warningsAsErrors = false
        baseline = file("lint-baseline.xml")
        disable += setOf(
            "ObsoleteLintCustomCheck",
            "DeprecatedApi",
            "UnusedResources",
            "IconMissingDensityFolder"
        )
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation("androidx.activity:activity:1.8.2")
    implementation(libs.constraintlayout)
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.android.gms:play-services-location:21.1.0")
    
    // Explicitly declare annotation dependencies with fixed versions
    implementation("androidx.annotation:annotation:1.7.1")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}