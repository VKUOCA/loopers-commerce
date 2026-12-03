dependencies {
    // add-ons
    implementation(project(":modules:jpa"))
    implementation(project(":supports:jackson"))
    implementation(project(":supports:logging"))
    implementation(project(":supports:monitoring"))

    // web
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${project.properties["springDocOpenApiVersion"]}")

    // querydsl
    implementation("com.querydsl:querydsl-jpa::jakarta")

    // security (비밀번호 해시만 사용)
    implementation("org.springframework.security:spring-security-crypto")

    // storage (S3 presigned URL)
    implementation(platform("software.amazon.awssdk:bom:${project.properties["awsSdkVersion"]}"))
    implementation("software.amazon.awssdk:s3")

    // test-fixtures
    testImplementation(testFixtures(project(":modules:jpa")))
}
