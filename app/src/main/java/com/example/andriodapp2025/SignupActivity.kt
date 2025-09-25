package com.example.andriodapp2025

import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.andriodapp2025.databinding.ActivitySignupBinding
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    private lateinit var supabase: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        supabase = createSupabaseClient(
            supabaseUrl = "https://opcbyshjkrphavtdnpjq.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9wY2J5c2hqa3JwaGF2dGRucGpxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTU3ODE4MzgsImV4cCI6MjA3MTM1NzgzOH0.1LeUeWYl3S00xQW7RFE3ZaxNHVeFsGcmKrrUBDmAzpg "

        ) {
            install(io.github.jan.supabase.auth.Auth)
            install(Postgrest)
        }

        binding.tvLoginTitleLink.setOnClickListener{startActivity(Intent(this, LoginActivity::class.java))}

        binding.btnSignup.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val firstName = binding.etFirstName.text.toString()
            val lastName = binding.etLastName.text.toString()
            val city = binding.etCity.text.toString()


            lifecycleScope.launch {
                try {
                    supabase.auth.signUpWith(Email) {
                        this.email = email
                        this.password = password

                    }
                    Log.v("SignupActivity", "About to create new user")
                    val newUser = supabase.postgrest
                        .from("MyAppInfo")
                        .insert(
                            mapOf(
                                "email" to email,
                                "first_name" to firstName,
                                "last_name" to lastName,
                                "city" to city
                            )
                        ) {
                            select()
                            //Log.v("SignupActivity", "Returning: $returning")
                        }.decodeSingle<MyAppInfo>()

                    Log.v("SignupActivity", "New User Created: $newUser")
                    Toast.makeText(this@SignupActivity, "New User Created!", Toast.LENGTH_SHORT)
                        .show()
                    startActivity(Intent(this@SignupActivity, DisplayActivity::class.java))
                    finish()
                } catch (e: Exception) {
                    Log.e("SignupActivity", "Exception: $e")
                    Toast.makeText(this@SignupActivity, e.message, Toast.LENGTH_SHORT).show()


                }

            }
        }

    }


}