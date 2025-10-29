package br.unisanta.approom.view

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import br.unisanta.approom.databinding.ActivityRegisterBinding
import br.unisanta.approom.db.AppDataBase
import br.unisanta.approom.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: AppDataBase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = Room.databaseBuilder(
            applicationContext,
            AppDataBase::class.java,
            "db-user"
        ).fallbackToDestructiveMigration()
            .build()

        binding.btnRegister.setOnClickListener {
            val username = binding.editUsername.text.toString()
            val password = binding.editPassword.text.toString()
            val name = binding.editName.text.toString()
            val age = binding.editAge.text.toString()
            val phone = binding.editPhone.text.toString()
            val course = binding.editCourse.text.toString()

            if (username.isEmpty() || password.isEmpty() || name.isEmpty() ||
                age.isEmpty() || phone.isEmpty() || course.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ageInt = age.toIntOrNull()
            if (ageInt == null || ageInt <= 0) {
                Toast.makeText(this, "Idade inválida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existingUser = withContext(Dispatchers.IO) {
                    db.userDao().getUserByUsername(username)
                }

                if (existingUser != null) {
                    Toast.makeText(this@RegisterActivity, "Usuário já existe", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val user = User(
                    username = username,
                    password = password,
                    name = name,
                    age = ageInt,
                    phone = phone,
                    course = course
                )

                withContext(Dispatchers.IO) {
                    db.userDao().insertUser(user)
                }

                Toast.makeText(this@RegisterActivity, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }
}