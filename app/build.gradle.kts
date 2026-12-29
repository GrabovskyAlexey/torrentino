plugins {
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
}

dependencies {
    implementation(project(":core"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    testImplementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly(project(":plugins:source:lostfilm"))
    testRuntimeOnly(project(":plugins:client:transmission"))
    testRuntimeOnly(project(":plugins:notifier:telegram"))
}
