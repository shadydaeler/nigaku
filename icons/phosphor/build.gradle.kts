plugins {
    alias(mihonx.plugins.android.library)
    alias(mihonx.plugins.compose)

    alias(mihonx.plugins.spotless)

    alias(libs.plugins.valkyrie)
}

android {
    namespace = "mihon.icons.phosphor"
}

spotless {
    format("svg") {
        target("src/**/*.svg")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

valkyrie {
    packageName = "mihon.icons.phosphor"
    generateAtSync = true

    imageVector {
        suppressUnusedReceiverWarning = true
    }

    iconPack {
        name = "Phosphor"
        targetSourceSet = "main"

        nested {
            name = "Regular"
            sourceFolder = "regular"
            autoMirror = false
        }

        nested {
            name = "Fill"
            sourceFolder = "fill"
            autoMirror = false
        }

        // https://github.com/ComposeGears/Valkyrie/pull/1019
        nested {
            name = "AutoMirrored"
            sourceFolder = "autoMirrored"
            autoMirror = true
        }
    }
}

dependencies {
    api(libs.androidx.compose.ui)
}
