package com.royalchain.myapplication

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.royalchain.myapplication.fragments.DashboardFragment
import com.royalchain.myapplication.fragments.EditorFragment
import com.royalchain.myapplication.fragments.AdvanceStatsFragment
import com.royalchain.myapplication.viewmodel.WordCounterViewModel

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewModel: WordCounterViewModel
    private var backPressCount = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Keep layout size unchanged when keyboard opens
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        viewModel = ViewModelProvider(this)[WordCounterViewModel::class.java]
        
        if (savedInstanceState == null) {
            showDashboardFragment()
        }
    }
    
    fun showDashboardFragment() {
        replaceFragment(DashboardFragment())
        backPressCount = 0
    }
    
    fun showEditorFragment(cardId: Long? = null) {
        val fragment = EditorFragment().apply {
            arguments = Bundle().apply {
                cardId?.let { putLong("card_id", it) }
            }
        }
        replaceFragment(fragment)
        backPressCount = 0
    }
    
    fun showAdvanceStatsFragment(cardId: Long? = null, textContent: String? = null) {
        val fragment = AdvanceStatsFragment().apply {
            arguments = Bundle().apply {
                cardId?.let { putLong("card_id", it) }
                textContent?.let { putString("text_content", it) }
            }
        }
        replaceFragment(fragment)
        backPressCount = 0
    }
    
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    
    override fun onBackPressed() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        
        when (currentFragment) {
            is AdvanceStatsFragment -> {
                showEditorFragment()
            }
            is EditorFragment -> {
                showDashboardFragment()
            }
            is DashboardFragment -> {
                if (backPressCount == 0) {
                    backPressCount++
                    // You could show a toast here: "Press back again to exit"
                } else {
                    super.onBackPressed()
                }
            }
            else -> {
                super.onBackPressed()
            }
        }
    }
}