// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
}
dependencies {
implementation libs.appcompat
implementation libs.material
implementation libs.activity
implementation libs.constraintlayout testImplementation libs.junit androidTestImplementation libs.ext.junit androidTestImplementation libs.espresso.core
implementation 'androidx.recyclerview:recyclerview:1.4.0' implementation 'androidx.lifecycle:lifecycle-viewmodel:2.11.0' implementation 'androidx.lifecycle:lifecycle-livedata:2.11.0' implementation libs.retrofit implementation(libs.converter.gson)
implementation libs.gson }