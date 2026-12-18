package com.example.inventariomovilti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inventariomovilti.data.RepositorioInventario

// Permite crear el ViewModel pasandole el repositorio
class InventarioViewModelFactory(
    private val repositorio: RepositorioInventario,
    private val avisarStockBajo: (String) -> Unit
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return InventarioViewModel(repositorio, avisarStockBajo) as T
    }
}
