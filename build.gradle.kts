plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

tasks.test {
    useJUnitPlatform()
}

// src/upstream holds the not yet ported upstream sources, kept byte for byte (see docs/PORT-1.7.10.md).
spotless {
    java {
        targetExclude("src/upstream/**")
    }
}
