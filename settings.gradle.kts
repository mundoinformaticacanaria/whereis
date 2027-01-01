pluginManagement {
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.jetbrains.kotlin.jvm" && requested.version == "2.3.10") {
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.10")
            }
        }
    }
    repositories {
        if (System.getProperty("whereis186OfflineRepo") != null) {
            exclusiveContent {
                forRepository {
                    maven {
                        val repoText = System.getProperty("whereis186OfflineRepo")
                            ?: error("whereis186OfflineRepo must name a provisioned local Maven repository")
                        val repoUri = java.net.URI(repoText)
                        require(repoUri.scheme == "file" && repoUri.authority == null) {
                            "whereis186OfflineRepo must be a local file URI"
                        }
                        require(java.nio.file.Files.isDirectory(java.nio.file.Paths.get(repoUri))) {
                            "whereis186OfflineRepo must already exist"
                        }
                        url = repoUri
                    }
                }
                filter {
                    includeVersion("com.google.errorprone", "error_prone_annotations", "2.27.0")
                }
            }
        }
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (System.getProperty("whereis186OfflineRepo") != null) {
            exclusiveContent {
                forRepository {
                    maven {
                        val repoText = System.getProperty("whereis186OfflineRepo")
                            ?: error("whereis186OfflineRepo must name a provisioned local Maven repository")
                        val repoUri = java.net.URI(repoText)
                        require(repoUri.scheme == "file" && repoUri.authority == null) {
                            "whereis186OfflineRepo must be a local file URI"
                        }
                        require(java.nio.file.Files.isDirectory(java.nio.file.Paths.get(repoUri))) {
                            "whereis186OfflineRepo must already exist"
                        }
                        url = repoUri
                    }
                }
                filter {
                    includeVersion("org.jetbrains.kotlin", "kotlin-scripting-compiler-embeddable", "2.3.10")
                    includeVersion("org.jetbrains.kotlin", "kotlin-scripting-compiler-impl-embeddable", "2.3.10")
                    includeVersion("org.jetbrains.kotlin", "kotlin-scripting-common", "2.3.10")
                    includeVersion("org.jetbrains.kotlin", "kotlin-scripting-jvm", "2.3.10")
                }
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "whereis"
include(":app")
include(":consent-domain")
