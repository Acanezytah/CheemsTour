package mx.itson.cheemstour

import mx.itson.cheemstour.utils.RetrofitUtil
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdate
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import mx.itson.cheemstour.entities.Trip

class TripFormActivity : AppCompatActivity(), View.OnClickListener, OnMapReadyCallback {

    var map : GoogleMap? = null
    lateinit var name : EditText
    lateinit var city : EditText
    lateinit var btnSave : Button
    var  latitude : Double = 0.0
    var longitude : Double = 0.0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_trip_form)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        name = findViewById(R.id.txt_name)
        city = findViewById(R.id.txt_city)
        btnSave = findViewById(R.id.btn_save)
        btnSave.setOnClickListener(this)

        var mapFragment = supportFragmentManager.findFragmentById(R.id.map_form) as SupportMapFragment
        mapFragment.getMapAsync(this)


    }

    override fun onClick(v: View?) {

        val nameText = name.text.toString()
        val cityText = city.text.toString()

        if (nameText.isEmpty() || cityText.isEmpty()) {
            Log.e("FORM", "Campos vacíos")
            Toast.makeText(this, "Los campos están vacíos", Toast.LENGTH_SHORT).show()
            return
        }

        if (latitude == 0.0 && longitude == 0.0) {
            Log.e("FORM", "No seleccionaste ubicación")
            Toast.makeText(this, "Selecciona una ubicación en el mapa", Toast.LENGTH_SHORT).show()
            return
        }

        val trip = Trip(
            name = nameText,
            city = cityText,
            latitude = latitude,
            longitude = longitude
        )

        val call = RetrofitUtil.getApi().saveTrip(trip)

        call.enqueue(object : retrofit2.Callback<Trip> {

            override fun onResponse(
                call: retrofit2.Call<Trip>,
                response: retrofit2.Response<Trip>
            ) {
                if (response.isSuccessful) {
                    Log.d("API", "Guardado correctamente")
                    Toast.makeText(this@TripFormActivity, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Log.e("API", "Error: ${response.code()}")
                    Toast.makeText(this@TripFormActivity, "Error al guardar", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(
                call: retrofit2.Call<mx.itson.cheemstour.entities.Trip>,
                t: Throwable
            ) {
                Log.e("API", t.message.toString())
                Toast.makeText(this@TripFormActivity, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onMapReady(googleMap: GoogleMap) {
        try {
            map = googleMap
            map!!.mapType = GoogleMap.MAP_TYPE_HYBRID

            map?.clear()

            var latLng = LatLng(0.0, 0.0)

            map?.addMarker(MarkerOptions().position(latLng).draggable(true))
            map?.moveCamera(CameraUpdateFactory.newLatLng(latLng))
            map?.animateCamera(CameraUpdateFactory.zoomTo(8f))

            map?.setOnMarkerDragListener(object: GoogleMap.OnMarkerDragListener{
                override fun onMarkerDrag(p0: Marker) {

                }

                override fun onMarkerDragEnd(marker: Marker) {
                    val latLng = marker.position
                    latitude = latLng.latitude
                    longitude = latLng.longitude

                    Log.d("Latitude", latitude.toString())
                    Log.d("Longitude", longitude.toString())
                }

                override fun onMarkerDragStart(p0: Marker) {

                }

            })

        }
        catch (ex : Exception){
            Log.e("Error loading map", ex.toString())
        }
    }
}