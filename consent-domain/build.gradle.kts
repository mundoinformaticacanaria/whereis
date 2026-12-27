plugins {
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.3.10")
}

val verifyConsent by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs the dependency-free consent state checks."
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("canaria.mundoinformatico.whereis.consent.ConsentChecksKt")
}

tasks.named("check") {
    dependsOn(verifyConsent)
}
