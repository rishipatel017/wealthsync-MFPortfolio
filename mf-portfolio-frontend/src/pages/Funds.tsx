import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import type { Fund } from '../lib/types'
import { Search, Star, TrendingUp, TrendingDown } from 'lucide-react'

const Funds = () => {
  const [searchQuery, setSearchQuery] = useState('')
  const [category, setCategory] = useState('')

  const { data: funds, isLoading } = useQuery({
    queryKey: ['funds', searchQuery, category],
    queryFn: async () => {
      const params = new URLSearchParams()
      if (searchQuery) params.append('keyword', searchQuery)
      if (category) params.append('category', category)
      const response = await api.get(`/funds/search?${params.toString()}&page=0&size=20`)
      return response.data.data.content as Fund[]
    },
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(value)
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Search Funds</h1>

      <div className="card mb-6">
        <div className="flex gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <input
              type="text"
              placeholder="Search funds by name, scheme code..."
              className="input-field pl-10"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
          <select
            className="input-field w-48"
            value={category}
            onChange={(e) => setCategory(e.target.value)}
          >
            <option value="">All Categories</option>
            <option value="Equity">Equity</option>
            <option value="Debt">Debt</option>
            <option value="Hybrid">Hybrid</option>
            <option value="ELSS">ELSS</option>
          </select>
        </div>
      </div>

      {isLoading ? (
        <div className="text-center py-8">Loading funds...</div>
      ) : funds && funds.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {funds.map((fund) => (
            <div key={fund.id} className="card hover:shadow-lg transition-shadow">
              <div className="flex justify-between items-start mb-3">
                <div>
                  <h3 className="font-semibold text-gray-900 line-clamp-2">{fund.name}</h3>
                  <p className="text-sm text-gray-500">{fund.schemeCode}</p>
                </div>
                <button className="text-gray-400 hover:text-yellow-500">
                  <Star className="w-5 h-5" />
                </button>
              </div>
              <div className="space-y-2 text-sm">
                <div className="flex justify-between">
                  <span className="text-gray-500">NAV</span>
                  <span className="font-medium">{formatCurrency(fund.nav)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Category</span>
                  <span className="font-medium">{fund.category}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Risk Level</span>
                  <span className="font-medium">{fund.riskLevel}</span>
                </div>
                {fund.returns1y && (
                  <div className="flex justify-between items-center">
                    <span className="text-gray-500">1Y Return</span>
                    <span className={`font-medium flex items-center ${
                      fund.returns1y >= 0 ? 'text-green-600' : 'text-red-600'
                    }`}>
                      {fund.returns1y >= 0 ? <TrendingUp className="w-4 h-4 mr-1" /> : <TrendingDown className="w-4 h-4 mr-1" />}
                      {fund.returns1y.toFixed(2)}%
                    </span>
                  </div>
                )}
              </div>
              <button className="btn-primary w-full mt-4">View Details</button>
            </div>
          ))}
        </div>
      ) : (
        <div className="text-center py-8 text-gray-500">No funds found</div>
      )}
    </div>
  )
}

export default Funds
