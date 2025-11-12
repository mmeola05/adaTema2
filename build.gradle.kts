plugins {
    id("java")
}

group = "com.marcmeola"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.postgresql:postgresql:42.7.8")
    implementation("com.mysql:mysql-connector-j:9.5.0")
}

tasks.test {
    useJUnitPlatform()
}