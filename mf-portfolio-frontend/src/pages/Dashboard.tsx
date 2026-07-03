import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import { TrendingUp, TrendingDown, Wallet, Calendar, Target, ArrowUpRight } from 'lucide-react'

const Dashboard = () => {
  const { data: portfolioSummary } = useQuery({
    queryKey: ['portfolio-summary'],
    queryFn: async () => {
      const response = await api.get('/portfolio/summary')
      return response.data.data
    },
  })

  const { data: sipSummary } = useQuery({
    queryKey: ['sip-summary'],
    queryFn: async () => {
      const response = await api.get('/sips/summary')
      return response.data.data
    },
  })

  const { data: goalSummary } = useQuery({
    queryKey: ['goal-summary'],
    queryFn: async () => {
      const response = await api.get('/goals/summary')
      return response.data.data
    },
  })

  const stats = [
    {
      name: 'Total Portfolio Value',
      value: portfolioSummary?.totalValue || 0,
      icon: Wallet,
      format: 'currency',
    },
    {
      name: 'Total Invested',
      value: portfolioSummary?.totalInvested || 0,
      icon: Wallet,
      format: 'currency',
    },
    {
      name: 'Profit/Loss',
      value: portfolioSummary?.totalProfitLoss || 0,
      icon: portfolioSummary?.totalProfitLoss >= 0 ? TrendingUp : TrendingDown,
      format: 'currency',
      color: portfolioSummary?.totalProfitLoss >= 0 ? 'text-green-600' : 'text-red-600',
    },
    {
      name: 'Active SIPs',
      value: sipSummary?.activeSIPCount || 0,
      icon: Calendar,
      format: 'number',
    },
    {
      name: 'Monthly SIP Amount',
      value: sipSummary?.totalActiveSIPAmount || 0,
      icon: Calendar,
      format: 'currency',
    },
    {
      name: 'In Progress Goals',
      value: goalSummary?.inProgressCount || 0,
      icon: Target,
      format: 'number',
    },
  ]

  const formatValue = (value: number, format: string) => {
    if (format === 'currency') {
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0,
      }).format(value)
    }
    return value.toString()
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Dashboard</h1>
      
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
        {stats.map((stat) => {
          const Icon = stat.icon
          return (
            <div key={stat.name} className="card">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-500">{stat.name}</p>
                  <p className={`text-2xl font-bold mt-1 ${stat.color || 'text-gray-900'}`}>
                    {formatValue(stat.value, stat.format)}
                  </p>
                </div>
                <div className="p-3 bg-primary-50 rounded-full">
                  <Icon className="w-6 h-6 text-primary-600" />
                </div>
              </div>
            </div>
          )
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-semibold text-gray-900">Quick Actions</h2>
          </div>
          <div className="space-y-3">
            <a href="/funds" className="flex items-center p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
              <ArrowUpRight className="w-5 h-5 text-primary-600 mr-3" />
              <span className="font-medium text-gray-700">Search Funds</span>
            </a>
            <a href="/portfolio" className="flex items-center p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
              <ArrowUpRight className="w-5 h-5 text-primary-600 mr-3" />
              <span className="font-medium text-gray-700">View Portfolio</span>
            </a>
            <a href="/sip" className="flex items-center p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
              <ArrowUpRight className="w-5 h-5 text-primary-600 mr-3" />
              <span className="font-medium text-gray-700">Start SIP</span>
            </a>
            <a href="/goals" className="flex items-center p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
              <ArrowUpRight className="w-5 h-5 text-primary-600 mr-3" />
              <span className="font-medium text-gray-700">Create Goal</span>
            </a>
          </div>
        </div>

        <div className="card">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Portfolio Performance</h2>
          <div className="h-64 flex items-center justify-center text-gray-400">
            <p>Chart will be displayed here</p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Dashboard
