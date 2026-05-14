package com.dairy.ksheera.ui.login

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.dairy.ksheera.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = (requireActivity().application as KsheeraApp).preferences

        // Auto login only if remember me was checked
        if (prefs.isLoggedIn && prefs.rememberMe) {
            findNavController().navigate(R.id.action_login_to_home)
            return
        }

        binding.btnLogin.setOnClickListener {
            val phone = binding.etPhoneNumber.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val rememberMe = binding.cbRememberMe.isChecked

            when {
                phone.isEmpty() ->
                    binding.etPhoneNumber.error = "Enter phone number"
                password.isEmpty() ->
                    binding.etPassword.error = "Enter password"
                else -> {
                    val savedPhone = prefs.farmerPhone
                    val savedPassword = prefs.farmerPassword

                    if (savedPhone.isEmpty()) {
                        binding.etPhoneNumber.error = "No account found. Please register first"
                    } else if (phone != savedPhone) {
                        binding.etPhoneNumber.error = "Phone number not registered"
                    } else if (password != savedPassword) {
                        binding.etPassword.error = "Wrong password"
                    } else {
                        prefs.isLoggedIn = true
                        prefs.rememberMe = rememberMe
                        findNavController().navigate(R.id.action_login_to_home)
                    }
                }
            }
        }

        binding.tvGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}