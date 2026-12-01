package com.example.practical

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var screenLogIn: View
    private lateinit var screenSignUp: View
    private lateinit var screenStart: View
    private lateinit var loadingOverlay: FrameLayout

    private lateinit var etLoginEmail: EditText
    private lateinit var etLoginPassword: EditText
    private lateinit var etSignUpEmail: EditText
    private lateinit var etSignUpPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // Views
        screenLogIn = findViewById(R.id.screenLogIn)
        screenSignUp = findViewById(R.id.screenSignUp)
        screenStart = findViewById(R.id.screenStart)
        loadingOverlay = findViewById(R.id.loadingOverlay)

        etLoginEmail = findViewById(R.id.etLoginEmail)
        etLoginPassword = findViewById(R.id.etLoginPassword)
        etSignUpEmail = findViewById(R.id.etSignUpEmail)
        etSignUpPassword = findViewById(R.id.etSignUpPassword)

        val btnNavToSignUp = findViewById<View>(R.id.btnNavToSignUp)
        val btnLogInTitleAction = findViewById<View>(R.id.btnLogInTitleAction)
        val btnLoginForgotPassword = findViewById<View>(R.id.btnLoginForgotPassword)
        val btnLogInSubmit = findViewById<MaterialButton>(R.id.btnLogInSubmit)

        val btnNavToLogIn = findViewById<View>(R.id.btnNavToLogIn)
        val btnSignUpTitleAction = findViewById<View>(R.id.btnSignUpTitleAction)
        val btnSignUpForgotPassword = findViewById<View>(R.id.btnSignUpForgotPassword)
        val btnSignUpSubmit = findViewById<MaterialButton>(R.id.btnSignUpSubmit)

        val btnStartExploring = findViewById<View>(R.id.btnStartExploring)

        // 1. Navigation from Login to Sign Up ("Create now")
        btnNavToSignUp.setOnClickListener {
            showScreen(screenSignUp)
        }

        // 2. Log In Actions
        btnLogInSubmit.setOnClickListener { performLogIn() }
        btnLogInTitleAction.setOnClickListener { performLogIn() }

        // 3. Forgot Password on Log In Screen
        btnLoginForgotPassword.setOnClickListener {
            sendPasswordReset(etLoginEmail.text.toString().trim())
        }

        // 4. Navigation from Sign Up to Log In ("Log in.")
        btnNavToLogIn.setOnClickListener {
            showScreen(screenLogIn)
        }

        // 5. Sign Up Actions
        btnSignUpSubmit.setOnClickListener { performSignUp() }
        btnSignUpTitleAction.setOnClickListener { performSignUp() }

        // 6. Forgot Password on Sign Up Screen
        btnSignUpForgotPassword.setOnClickListener {
            sendPasswordReset(etSignUpEmail.text.toString().trim())
        }

        // 7. Starting Screen Action ("Start exploring ->")
        btnStartExploring.setOnClickListener {
            Toast.makeText(this, "Home screen is work in progress!", Toast.LENGTH_LONG).show()
        }

        // Check if user is already logged in
        if (auth.currentUser != null) {
            showScreen(screenStart)
        } else {
            showScreen(screenLogIn)
        }
    }

    private fun showScreen(screenToShow: View) {
        screenLogIn.visibility = View.GONE
        screenSignUp.visibility = View.GONE
        screenStart.visibility = View.GONE
        screenToShow.visibility = View.VISIBLE
    }

    private fun performLogIn() {
        val email = etLoginEmail.text.toString().trim()
        val password = etLoginPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter your email and password", Toast.LENGTH_SHORT).show()
            return
        }

        loadingOverlay.visibility = View.VISIBLE

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Logged in successfully!", Toast.LENGTH_SHORT).show()
                showScreen(screenStart)
            }
            .addOnFailureListener { e ->
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Log in failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }

    private fun performSignUp() {
        val email = etSignUpEmail.text.toString().trim()
        val password = etSignUpPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter your email and password", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        loadingOverlay.visibility = View.VISIBLE

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                showScreen(screenStart)
            }
            .addOnFailureListener { e ->
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Sign up failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }

    private fun sendPasswordReset(email: String) {
        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email address first", Toast.LENGTH_LONG).show()
            return
        }

        loadingOverlay.visibility = View.VISIBLE

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Password reset email sent to $email", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                loadingOverlay.visibility = View.GONE
                Toast.makeText(this, "Failed to send reset email: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }
}