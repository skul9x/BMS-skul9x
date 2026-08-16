package com.example.bms_skul9x

import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestPermissionTest {

    private lateinit var manifestDoc: Document
    private lateinit var manifestContent: String

    @Before
    fun setUp() {
        // Look for AndroidManifest.xml in standard paths
        val possiblePaths = listOf(
            "src/main/AndroidManifest.xml",
            "app/src/main/AndroidManifest.xml",
            "../app/src/main/AndroidManifest.xml"
        )
        val manifestFile = possiblePaths.map { File(it) }.firstOrNull { it.exists() }
            ?: throw IllegalStateException("AndroidManifest.xml not found in paths: $possiblePaths")

        manifestContent = manifestFile.readText()

        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = true
        val builder = factory.newDocumentBuilder()
        manifestDoc = builder.parse(manifestFile)
    }

    @Test
    fun verifyLegacyBluetoothPermissions() {
        val usesPermissions = manifestDoc.getElementsByTagName("uses-permission")
        val permissions = extractPermissionNodes(usesPermissions)

        val bluetooth = permissions.find { it.first == "android.permission.BLUETOOTH" }
        assertThat(bluetooth).isNotNull()
        assertThat(bluetooth?.second?.get("android:maxSdkVersion")).isEqualTo("30")

        val bluetoothAdmin = permissions.find { it.first == "android.permission.BLUETOOTH_ADMIN" }
        assertThat(bluetoothAdmin).isNotNull()
        assertThat(bluetoothAdmin?.second?.get("android:maxSdkVersion")).isEqualTo("30")
    }

    @Test
    fun verifyLocationPermissionsWithMaxSdkVersion30() {
        val usesPermissions = manifestDoc.getElementsByTagName("uses-permission")
        val permissions = extractPermissionNodes(usesPermissions)

        val fineLoc = permissions.find { it.first == "android.permission.ACCESS_FINE_LOCATION" }
        assertThat(fineLoc).isNotNull()
        assertThat(fineLoc?.second?.get("android:maxSdkVersion")).isEqualTo("30")

        val coarseLoc = permissions.find { it.first == "android.permission.ACCESS_COARSE_LOCATION" }
        assertThat(coarseLoc).isNotNull()
        assertThat(coarseLoc?.second?.get("android:maxSdkVersion")).isEqualTo("30")
    }

    @Test
    fun verifyAndroid12BluetoothPermissions() {
        val usesPermissions = manifestDoc.getElementsByTagName("uses-permission")
        val permissions = extractPermissionNodes(usesPermissions)

        val btScan = permissions.find { it.first == "android.permission.BLUETOOTH_SCAN" }
        assertThat(btScan).isNotNull()
        assertThat(btScan?.second?.get("android:usesPermissionFlags")).isEqualTo("neverForLocation")

        val btConnect = permissions.find { it.first == "android.permission.BLUETOOTH_CONNECT" }
        assertThat(btConnect).isNotNull()
    }

    @Test
    fun verifyBleHardwareFeatureRequirement() {
        val usesFeatures = manifestDoc.getElementsByTagName("uses-feature")
        var foundBle = false
        var isRequired = false

        for (i in 0 until usesFeatures.length) {
            val node = usesFeatures.item(i) as? Element ?: continue
            val name = node.getAttribute("android:name")
            if (name == "android.hardware.bluetooth_le") {
                foundBle = true
                isRequired = node.getAttribute("android:required") == "true"
            }
        }

        assertThat(foundBle).isTrue()
        assertThat(isRequired).isTrue()
    }

    @Test
    fun verifyBmsApplicationConfigured() {
        val applicationNodes = manifestDoc.getElementsByTagName("application")
        assertThat(applicationNodes.length).isGreaterThan(0)
        val appElement = applicationNodes.item(0) as Element
        assertThat(appElement.getAttribute("android:name")).isEqualTo(".BmsApplication")
    }

    private fun extractPermissionNodes(nodes: NodeList): List<Pair<String, Map<String, String>>> {
        val result = mutableListOf<Pair<String, Map<String, String>>>()
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as? Element ?: continue
            val name = node.getAttribute("android:name")
            val attrs = mutableMapOf<String, String>()
            for (j in 0 until node.attributes.length) {
                val attr = node.attributes.item(j)
                attrs[attr.nodeName] = attr.nodeValue
            }
            result.add(name to attrs)
        }
        return result
    }
}
