package com.royalchain.myapplication.utils

class UndoRedoManager(private val maxHistorySize: Int = 500) {
    private val undoStack = mutableListOf<String>()
    private val redoStack = mutableListOf<String>()
    
    fun saveState(text: String) {
        if (undoStack.isEmpty() || undoStack.last() != text) {
            undoStack.add(text)
            if (undoStack.size > maxHistorySize) {
                undoStack.removeAt(0)
            }
            redoStack.clear()
        }
    }
    
    fun undo(): String? {
        if (undoStack.size <= 1) return null
        
        val currentText = undoStack.removeAt(undoStack.size - 1)
        redoStack.add(currentText)
        
        return undoStack.lastOrNull()
    }
    
    fun redo(): String? {
        if (redoStack.isEmpty()) return null
        
        val text = redoStack.removeAt(redoStack.size - 1)
        undoStack.add(text)
        
        return text
    }
    
    fun canUndo(): Boolean = undoStack.size > 1
    
    fun canRedo(): Boolean = redoStack.isNotEmpty()
    
    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
