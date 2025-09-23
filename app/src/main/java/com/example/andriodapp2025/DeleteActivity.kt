package com.example.andriodapp2025

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.andriodapp2025.databinding.ActivityDeleteBinding
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.SignOutScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.result.PostgrestResult
import io.github.jan.supabase.supabaseJson
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DeleteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeleteBinding

    private lateinit var supabase: SupabaseClient

    //private var emailToDelete: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDeleteBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)

        supabase = createSupabaseClient(
            supabaseUrl = "https://opcbyshjkrphavtdnpjq.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9wY2J5c2hqa3JwaGF2dGRucGpxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTU3ODE4MzgsImV4cCI6MjA3MTM1NzgzOH0.1LeUeWYl3S00xQW7RFE3ZaxNHVeFsGcmKrrUBDmAzpg "

        ){
            install(io.github.jan.supabase.auth.Auth)
            install(Postgrest)
        }
        binding.btnUpdate.setOnClickListener {
            lifecycleScope.launch {
                try {
                    supabase.auth.currentUserOrNull()?.email?.let { email ->
                    val result: PostgrestResult = supabase.postgrest
                        .from("MyAppInfo")
                        .delete {
                            filter {
                                eq("email", email)
                            }
                        }

                    supabase.auth.signOut(SignOutScope.GLOBAL)
                    Toast.makeText(
                        this@DeleteActivity,
                        "Account deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()

                } ?:run {
                        Toast.makeText(this@DeleteActivity, "No user logged in", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@DeleteActivity, e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                try {
                    Log.d("DisplayActivity", "Logout button clicked. Attempting to sign out.")
                    supabase.auth.signOut() // Perform Supabase sign out
                    Toast.makeText(this@DeleteActivity, "Logged out successfully", Toast.LENGTH_SHORT).show()


                    // Navigate to LoginActivity and clear back stack
                    val intent = Intent(this@DeleteActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish() // Finish current activity (DisplayActivity)
                    Log.d("DisplayActivity", "Navigated to LoginActivity.")


                } catch (e: Exception) {
                    Log.e("DisplayActivity", "Logout failed: ${e.message}", e)
                    Toast.makeText(this@DeleteActivity, "Logout failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } //end Logout Button Logic


    }

}