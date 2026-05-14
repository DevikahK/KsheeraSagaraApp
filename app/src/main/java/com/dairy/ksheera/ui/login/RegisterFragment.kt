package com.dairy.ksheera.ui.login

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.dairy.ksheera.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = (requireActivity().application as KsheeraApp).preferences

        binding.btnRegister.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val village = binding.etVillage.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val rememberMe = binding.cbRememberMe.isChecked

            when {
                name.isEmpty() ->
                    binding.etFullName.error = "Enter your name"
                phone.isEmpty() || phone.length < 10 ->
                    binding.etPhone.error = "Enter valid 10-digit phone"
                password.length < 4 ->
                    binding.etPassword.error = "Password must be at least 4 characters"
                else -> {
                    lifecycleScope.launch {
                        // Clear old DB data only
                        val app = requireActivity().application as KsheeraApp
                        app.repository.clearAllData()

                        // Save new user credentials
                        prefs.farmerName = name
                        prefs.farmerPhone = phone
                        prefs.farmerPassword = password
                        prefs.farmerVillage = village
                        prefs.isLoggedIn = true
                        prefs.rememberMe = rememberMe

                        Toast.makeText(requireContext(),
                            "Account created! Welcome $name",
                            Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_register_to_home)
                    }
                }
            }
        }
        binding.tvGoToLogin.setOnClickListener {
            findNavController().navigate(R.id.action_register_to_login)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}