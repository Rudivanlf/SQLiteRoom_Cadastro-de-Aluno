package br.unisanta.approom.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import br.unisanta.approom.databinding.ActivityMainBinding
import br.unisanta.approom.db.AppDataBase
import br.unisanta.approom.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDataBase
    private var currentUser: User? = null
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = Room.databaseBuilder(
            applicationContext,
            AppDataBase::class.java,
            "db-user"
        ).fallbackToDestructiveMigration()
            .build()

        userId = intent.getIntExtra("USER_ID", -1)
        if (userId == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        loadUserData()

        binding.btnUpdate.setOnClickListener {
            updateUserData()
        }

        binding.btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            currentUser = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }

            currentUser?.let { user ->
                binding.editName.setText(user.name)
                binding.editAge.setText(user.age.toString())
                binding.editPhone.setText(user.phone)
                binding.editCourse.setText(user.course)
                binding.txtWelcome.text = "Bem-vindo, ${user.name}!"
            }
        }
    }

    private fun updateUserData() {
        val name = binding.editName.text.toString()
        val age = binding.editAge.text.toString()
        val phone = binding.editPhone.text.toString()
        val course = binding.editCourse.text.toString()

        if (name.isEmpty() || age.isEmpty() || phone.isEmpty() || course.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        val ageInt = age.toIntOrNull()
        if (ageInt == null || ageInt <= 0) {
            Toast.makeText(this, "Idade inválida", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            currentUser?.let { user ->
                val updatedUser = user.copy(
                    name = name,
                    age = ageInt,
                    phone = phone,
                    course = course
                )

                withContext(Dispatchers.IO) {
                    db.userDao().updateUser(updatedUser)
                }

                currentUser = updatedUser
                binding.txtWelcome.text = "Bem-vindo, ${updatedUser.name}!"
                Toast.makeText(this@MainActivity, "Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}