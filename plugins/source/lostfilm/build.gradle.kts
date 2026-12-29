dependencies {
    // plugin-api is provided by the host application's classloader at runtime
    compileOnly(project(":plugin-api"))
    testImplementation(project(":plugin-api"))
}
