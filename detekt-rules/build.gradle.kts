plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.detekt)
}

dependencies {
    implementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
    testImplementation(libs.junit)
}

detekt {
    config.setFrom(files("$rootDir/detekt.yml"))
    autoCorrect = true
}
