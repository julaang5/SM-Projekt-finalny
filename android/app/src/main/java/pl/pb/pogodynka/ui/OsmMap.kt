package pl.pb.pogodynka.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import pl.pb.pogodynka.data.Place

/** Mapa OpenStreetMap (biblioteka osmdroid) z pinezką wybranego miejsca. */
@Composable
fun OsmMap(place: Place, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(11.0)
            }
        },
        update = { map ->
            val point = GeoPoint(place.latitude, place.longitude)
            map.overlays.removeAll { it is Marker }
            map.overlays.add(Marker(map).apply {
                position = point
                title = place.name
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            })
            map.controller.setCenter(point)
            map.invalidate()
        },
        onRelease = { map -> map.onDetach() }
    )
}
