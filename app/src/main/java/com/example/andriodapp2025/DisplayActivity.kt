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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class UserProfile(
    @SerialName("email") val email: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    @SerialName("city") val city: String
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
            install(io.github.jan.supabase.auth.Auth){
                autoLoadFromStorage = true
            }
            install(Postgrest)
        }

        //Navigate to the Update screen
        binding.btnUpdate.setOnClickListener {
            val intent = Intent(this, UpdateActivity::class.java)
            startActivity(intent)
        }


        //Navigate to the Delete screen
        binding.btnDelete.setOnClickListener {
            startActivity(Intent(this, DeleteActivity::class.java))
        }
        //launch and display current users profile


        lifecycleScope.launch{
            try{
                delay(200)
                //get the current session user or null if none
                val session = supabase.auth.currentSessionOrNull()
                Log.v("DisplayActivity", "Session: $session")
                val userEmail = session?.user?.email
                    ?: run{
                        Toast.makeText(this@DisplayActivity, "No user logged in", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                //Query via the from() method instead of supabase
                val userRecord = supabase
                    .from("MyAppInfo")
                    .select(columns = Columns.list("email","first_name", "last_name", "city")){
                        single()//grab a single row of data
                        //limit(1)
                        filter {
                            eq("email", userEmail)
                        }
                    }
                    .decodeAs<UserProfile>()
                Log.v("DisplayActivity", "User record: $userRecord")


                binding.tvWelcome.text = getString(R.string.welcome_text, userRecord.firstName)
                binding.tvEmail.text = getString(R.string.email_label, userRecord.email)
                binding.tvName.text = getString(R.string.name_label, userRecord.firstName, userRecord.lastName)
                binding.tvCity.text = getString(R.string.city_label, userRecord.city)


            }catch(e: Exception){
                Log.e("DisplayActivity", "Exception: $e")
                Toast.makeText(this@DisplayActivity, "Failed to load profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }


        // --- Logout Button Click Listener with inline logic ---
        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                try {
                    Log.d("DisplayActivity", "Logout button clicked. Attempting to sign out.")
                    supabase.auth.signOut() // Perform Supabase sign out
                    Toast.makeText(this@DisplayActivity, "Logged out successfully", Toast.LENGTH_SHORT).show()


                    // Navigate to LoginActivity and clear back stack
                    val intent = Intent(this@DisplayActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish() // Finish current activity (DisplayActivity)
                    Log.d("DisplayActivity", "Navigated to LoginActivity.")


                } catch (e: Exception) {
                    Log.e("DisplayActivity", "Logout failed: ${e.message}", e)
                    Toast.makeText(this@DisplayActivity, "Logout failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }


}