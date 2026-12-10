import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Dados do PostgreSQL no Aiven: ficam no local.properties (NÃO vai para o GitHub), igual ao config.local.php.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun prop(nome: String, padrao: String = "") = (localProps.getProperty(nome) ?: padrao).replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.barbermanager.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.barbermanager.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "DB_HOST", "\"${prop("db.host")}\"")
        buildConfigField("int", "DB_PORT", prop("db.port", "5432"))
        buildConfigField("String", "DB_USER", "\"${prop("db.user")}\"")
        buildConfigField("String", "DB_PASS", "\"${prop("db.pass")}\"")
        buildConfigField("String", "DB_NAME", "\"${prop("db.name", "defaultdb")}\"")

        // Login do app (também no local.properties). Se não preencher, fica admin / admin123.
        buildConfigField("String", "APP_USER", "\"${prop("app.user", "admin")}\"")
        buildConfigField("String", "APP_PASS", "\"${prop("app.pass", "admin123")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Driver JDBC do PostgreSQL. Fica na 42.2.8 de propósito: da 42.2.9 em diante o driver usa
    // java.lang.management.ManagementFactory, que não existe no Android (o app dá NoClassDefFoundError).
    implementation("org.postgresql:postgresql:42.2.8")
}
