import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import type { Portfolio } from '../lib/types'
import { TrendingUp, TrendingDown, Star, StarOff } from 'lucide-react'

const Portfolio = () => {
  const { data: portfolio, isLoading } = useQuery({
    queryKey: ['portfolio'],
    queryFn: async () => {
      const response = await api.get('/portfolio')
      return response.data.data as Portfolio[]
    },
  })

  const { data: watchlist } = useQuery({
    queryKey: ['watchlist'],
    queryFn: async () => {
      const response = await api.get('/portfolio/watchlist')
      return response.data.data as Portfolio[]
    },
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(value)
  }

  const formatPercentage = (value: number) => {
    return `${value >= 0 ? '+' : ''}${value.toFixed(2)}%`
  }

  if (isLoading) {
    return <div className="text-center py-8">Loading portfolio...</div>
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Portfolio</h1>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Holdings</h2>
          {portfolio && portfolio.length > 0 ? (
            <div className="space-y-4">
              {portfolio.map((item) => (
                <div key={item.id} className="border-b border-gray-200 pb-4 last:border-0">
                  <div className="flex justify-between items-start mb-2">
                    <div>
                      <h3 className="font-medium text-gray-900">{item.fundName}</h3>
                      <p className="text-sm text-gray-500">{item.schemeCode}</p>
                    </div>
                    <div className="text-right">
                      <p className="font-semibold text-gray-900">{formatCurrency(item.currentValue)}</p>
                      <p className={`text-sm ${item.profitLoss >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                        {formatPercentage(item.profitLossPercentage)}
                      </p>
                    </div>
                  </div>
                  <div className="grid grid-cols-3 gap-4 text-sm">
                    <div>
                      <p className="text-gray-500">Units</p>
                      <p className="font-medium">{item.unitsHeld.toFixed(4)}</p>
                    </div>
                    <div>
                      <p className="text-gray-500">Avg Cost</p>
                      <p className="font-medium">{formatCurrency(item.averageCost)}</p>
                    </div>
                    <div>
                      <p className="text-gray-500">Invested</p>
                      <p className="font-medium">{formatCurrency(item.investedAmount)}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-gray-500 text-center py-8">No holdings found</p>
          )}
        </div>

        <div className="card">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Watchlist</h2>
          {watchlist && watchlist.length > 0 ? (
            <div className="space-y-4">
              {watchlist.map((item) => (
                <div key={item.id} className="flex items-center justify-between border-b border-gray-200 pb-4 last:border-0">
                  <div>
                    <h3 className="font-medium text-gray-900">{item.fundName}</h3>
                    <p className="text-sm text-gray-500">{item.schemeCode}</p>
                  </div>
                  <button className="text-primary-600 hover:text-primary-700">
                    <StarOff className="w-5 h-5" />
                  </button>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-gray-500 text-center py-8">No funds in watchlist</p>
          )}
        </div>
      </div>
    </div>
  )
}

export default Portfolio
