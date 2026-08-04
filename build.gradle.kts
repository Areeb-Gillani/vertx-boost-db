plugins {
    id("java")
    id("maven-publish")
}

group = "io.github.areebgillani"
version = "2.1.1"
val vertxVersion = "5.1.5"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = rootProject.name
            version = project.version.toString()
            from(components["java"])
        }
    }
}
tasks.publishToMavenLocal {
    dependsOn(tasks.build)
    onlyIf {
        true
    }
}
repositories {
    mavenCentral()
}

dependencies {
    compileOnly("io.vertx:vertx-web:$vertxVersion")
    compileOnly("io.vertx:vertx-mysql-client:$vertxVersion")
    compileOnly("io.vertx:vertx-pg-client:$vertxVersion")
    compileOnly("io.vertx:vertx-oracle-client:$vertxVersion")
    compileOnly("io.vertx:vertx-mssql-client:$vertxVersion")
    compileOnly("io.vertx:vertx-db2-client:$vertxVersion")
    compileOnly("io.vertx:vertx-mongo-client:$vertxVersion")
    compileOnly("io.vertx:vertx-cassandra-client:$vertxVersion")
    implementation("io.vertx:vertx-sql-client-templates:$vertxVersion")
    implementation("io.vertx:vertx-core-logging:$vertxVersion")
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")
}
