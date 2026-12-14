plugins {
    kotlin("jvm")
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":proto"))
    implementation("io.grpc:grpc-netty-shaded:1.82.1")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.kb.chat.client.ClientKt")
}