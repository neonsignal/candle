package com.cosmos.candelabra.ui.overview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.cosmos.candelabra.R
import com.cosmos.candelabra.data.model.Resource
import com.cosmos.candelabra.databinding.FragmentOverviewBinding
import com.cosmos.candelabra.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OverviewFragment : BaseFragment() {

    private var _binding: FragmentOverviewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OverviewViewModel by viewModels()

    private lateinit var overviewAdapter: OverviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initToolbar()
        initRecyclerView()
        bindViewModel()
    }

    private fun initToolbar() {
        binding.includeAppbar.toolbar.title = getString(R.string.overview_fragment_title)
    }

    private fun initRecyclerView() {
        overviewAdapter = OverviewAdapter()
        binding.listQuotes.apply {
            layoutManager = GridLayoutManager(context, 3)
            adapter = overviewAdapter
        }
    }

    private fun bindViewModel() {
        viewModel.userQuotes.observe(viewLifecycleOwner) {
            overviewAdapter.submitList(it) {
                viewModel.fetchQuotesInRealTime(it)
            }
        }
        viewModel.quotes.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Error -> {
                    // TODO
                }
                is Resource.Loading -> {
                    // TODO
                }
                is Resource.Success -> {
                    overviewAdapter.updateList(it.data!!)
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopFetchingQuotes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
