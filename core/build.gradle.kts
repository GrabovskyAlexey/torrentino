plugins {
    `java-library`
    alias(libs.plugins.kotlin.spring)
}

dependencies {
    api(project(":plugin-api"))
    api(platform(libs.spring.boot.dependencies))

    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    runtimeOnly("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
