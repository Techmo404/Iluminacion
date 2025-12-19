package com.example.iluminacion


import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // carga la interfaz principal
        setContentView(R.layout.activity_main)

        // referencias a elementos de la interfaz
        val txtLuz = findViewById<TextView>(R.id.txtLuz)
        val txtEstado = findViewById<TextView>(R.id.txtEstado)
        val btnAuto = findViewById<Button>(R.id.btnAutomatico)
        val btnToggle = findViewById<Button>(R.id.btnToggle)

        // referencia a la base de datos firebase
        val db = FirebaseDatabase.getInstance().reference

        // escucha en tiempo real el nivel de luz
        db.child("luces").child("nivel_luz")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    // muestra el nivel de luz en pantalla
                    txtLuz.text = snapshot.value.toString()
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        // activa el modo automatico
        btnAuto.setOnClickListener {
            db.child("luces").child("modo").setValue("automatico")
        }

        // cambia entre encendido y apagado en modo manual
        btnToggle.setOnClickListener {
            db.child("luces").child("modo").setValue("manual")
            db.child("luces").child("estado").get()
                .addOnSuccessListener {
                    val actual = it.value.toString()
                    val nuevo = if (actual == "ENCENDIDO") "APAGADO" else "ENCENDIDO"
                    db.child("luces").child("estado").setValue(nuevo)
                }
        }

        // escucha el estado de la luz
        db.child("luces").child("estado")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val estado = snapshot.value?.toString() ?: "APAGADO"
                    txtEstado.text = estado

                    // cambia el fondo segun el estado
                    if (estado == "ENCENDIDO") {
                        txtEstado.setBackgroundResource(R.drawable.estado_round_on)
                    } else {
                        txtEstado.setBackgroundResource(R.drawable.estado_round_off)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
