package com.example.andriodapp2025

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.util.Log
import com.example.andriodapp2025.databinding.ActivityLoginBinding
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.launch

class Login : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private lateinit var supabase: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        supabase = createSupabaseClient(
            supabaseUrl = "https://opcbyshjkrphavtdnpjq.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9wY2J5c2hqa3JwaGF2dGRucGpxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTU3ODE4MzgsImV4cCI6MjA3MTM1NzgzOH0.1LeUeWYl3S00xQW7RFE3ZaxNHVeFsGcmKrrUBDmAzpg "

        ){
            install(io.github.jan.supabase.auth.Auth)
            install(Postgrest)

        }

        binding.tvSignupLink.setOnClickListener{startActivity(Intent(this, SignupActivity::class.java))}

        binding.btnLogin.setOnClickListener{
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()

            lifecycleScope.launch {
                try{
                    Log.v("Activity", "Trying to login")
                    supabase.auth.signInWith(Email){
                        this.email = email
                        this.password = password
                    }
                    startActivity(Intent(this@Login, DisplayActivity::class.java))
                    finish()
                }catch(e: Exception){
                    Toast.makeText(this@Login, "login failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            }
        }
    }







}