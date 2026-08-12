plugins {
    id("java")
}

group = "ru.otus"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.hibernate.orm:hibernate-core:7.4.5.Final")
    implementation("ch.qos.logback:logback-classic:1.5.18")
    implementation("org.flywaydb:flyway-core:12.6.2")
    runtimeOnly("org.flywaydb:flyway-database-postgresql:12.6.2")
    implementation("org.postgresql:postgresql:42.7.10")

    implementation("org.eclipse.jetty:jetty-server:12.1.9")
    implementation("org.eclipse.jetty.ee10:jetty-ee10-servlet:12.1.9")
    implementation("jakarta.servlet:jakarta.servlet-api:6.0.0")

    implementation("org.freemarker:freemarker:2.3.34")
}

tasks.withType<JavaExec> {
    systemProperty("stdout.encoding", "UTF-8")
    systemProperty("stderr.encoding", "UTF-8")
}
