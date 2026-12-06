package org.setu.returnpoint

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)

        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load return points
        loadMarkers()
    }

    private fun loadMarkers() {

        // Only points with a location can go on the map.
        val points = AppData.returnPoints.findAll()
            .filter { it.latitude != null && it.longitude != null }

        points.forEach { point ->

            val position = GeoPoint(
                point.latitude!!,
                point.longitude!!
            )

            val marker = Marker(mapView)

            marker.position = position
            marker.title = point.name
            marker.snippet = point.town

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { _, _ ->

                displayPlace(point)

                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        if (points.isEmpty()) {
            // Nothing to show: centre on Ireland and say why the map is empty.
            txtTitle.setText(R.string.map_empty)
            mapView.controller.setZoom(7.0)
            mapView.controller.setCenter(GeoPoint(53.4, -7.9))
        } else if (points.size == 1) {
            val only = points.first()
            mapView.controller.setZoom(15.0)
            mapView.controller.setCenter(GeoPoint(only.latitude!!, only.longitude!!))
        } else {
            // Zoom so every marker fits. This has to wait until the map
            // has been laid out, because it needs the map's size.
            val box = BoundingBox.fromGeoPoints(
                points.map { GeoPoint(it.latitude!!, it.longitude!!) }
            )
            mapView.post {
                mapView.zoomToBoundingBox(box, false, 100)
            }
        }

        mapView.invalidate()
    }

    private fun displayPlace(point: ReturnPoint) {

        txtTitle.text = point.name

        txtDescription.text = getString(
            R.string.map_description,
            point.address,
            point.town,
            point.returnMethod.label
        )

        if (point.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(point.imageUri)
            )
        } else {
            imgPlace.setImageDrawable(null)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }
}
