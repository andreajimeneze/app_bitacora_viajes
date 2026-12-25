package com.example.renecarreras.ui.Interface

interface OnItemInterface<T: ItemAdapter> {
    var items: List<T>
    fun onItemClick(item: T)
    fun onActionClick(item: T)
}