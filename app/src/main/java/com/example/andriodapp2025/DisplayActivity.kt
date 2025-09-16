package com.example.andriodapp2025

import android.content.Intent
import android.os.Bundle
import android.provider.SyncStateContract
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.trusted.TrustedWebActivityDisplayMode
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.andriodapp2025.databinding.ActivityDisplayBinding
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.result.PostgrestResult
import kotlinx.coroutines.launch

data class UserProfile(
    val email:String,
    val first_name: String,
    val last_name: String,
    val city: String,
)

class DisplayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDisplayBinding

    private lateinit var supabase: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDisplayBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        supabase = createSupabaseClient(
            supabaseUrl = "https://opcbyshjkrphavtdnpjq.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9wY2J5c2hqa3JwaGF2dGRucGpxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTU3ODE4MzgsImV4cCI6MjA3MTM1NzgzOH0.1LeUeWYl3S00xQW7RFE3ZaxNHVeFsGcmKrrUBDmAzpg "

        ){
            install(io.github.jan.supabase.auth.Auth)
            install(Postgrest)
        }

        //Navigate to the Update screen
        binding.btnUpdate.setOnClickListener {
            val intent = Intent(this, UpdateActivity::class.java)
            startActivity(intent)
        }

        //Navigate to the Delete Screen
        binding.btnDelete.setOnClickListener {
            startActivity(Intent(this, DeleteActivity::class.java))
        }

        lifecycleScope.launch{
            try {
                //get the current session user or null if none
                val session = supabase.auth.currentSessionOrNull()
                Log.v("DisplayActivity", "Session: $session")
                val userEmail = session?.user?.email
                    ?: run{
                        Toast.makeText(this@DisplayActivity, "No user logged in", Toast.LENGTH_SHORT).show()
                        return@launch

                    }
                    //Query via the from() method instead of supabase postgrest
                val userRecord = supabase
                    .from("MyAppInfo")
                    .select(columns = Columns.list("first_name", "last_name", "city")){
                        single()
                        limit(1)
                    }
                    .decodeSingle<UserProfile>()

                binding.tvWelcome.text = getString(R.string.welcome_text, userRecord.first_name.toString())
                binding.tvEmail.text = getString(R.string.email_label, userRecord.email.toString())
                binding.tvName.text = getString(R.string.name_label, userRecord.first_name.toString(), userRecord.last_name.toString())
                binding.tvCity.text = getString(R.string.city_label, userRecord.city.toString())

            }catch (e: Exception){
                Toast.makeText(this@DisplayActivity, "Failed to load profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }


        }


    }


}