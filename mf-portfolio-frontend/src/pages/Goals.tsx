import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import type { Goal } from '../lib/types'
import { Plus, Target, TrendingUp, Calendar } from 'lucide-react'

const Goals = () => {
  const { data: goals, isLoading } = useQuery({
    queryKey: ['goals'],
    queryFn: async () => {
      const response = await api.get('/goals')
      return response.data.data as Goal[]
    },
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(value)
  }

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    })
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'IN_PROGRESS':
        return 'bg-blue-100 text-blue-800'
      case 'ACHIEVED':
        return 'bg-green-100 text-green-800'
      case 'DELAYED':
        return 'bg-yellow-100 text-yellow-800'
      case 'CANCELLED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getProgressPercentage = (current: number, target: number) => {
    return Math.min((current / target) * 100, 100)
  }

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Financial Goals</h1>
        <button className="btn-primary flex items-center">
          <Plus className="w-5 h-5 mr-2" />
          New Goal
        </button>
      </div>

      {isLoading ? (
        <div className="text-center py-8">Loading goals...</div>
      ) : goals && goals.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {goals.map((goal) => {
            const progress = getProgressPercentage(goal.currentAmount, goal.targetAmount)
            return (
              <div key={goal.id} className="card">
                <div className="flex justify-between items-start mb-4">
                  <div className="flex items-center">
                    <div className="p-3 bg-primary-50 rounded-full mr-3">
                      <Target className="w-6 h-6 text-primary-600" />
                    </div>
                    <div>
                      <h3 className="font-semibold text-gray-900">{goal.name}</h3>
                      <span className={`px-2 py-1 rounded-full text-xs font-medium ${getStatusColor(goal.status)}`}>
                        {goal.status.replace('_', ' ')}
                      </span>
                    </div>
                  </div>
                </div>
                
                <div className="mb-4">
                  <div className="flex justify-between text-sm mb-2">
                    <span className="text-gray-500">Progress</span>
                    <span className="font-medium">{progress.toFixed(0)}%</span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-2">
                    <div
                      className="bg-primary-600 h-2 rounded-full transition-all"
                      style={{ width: `${progress}%` }}
                    />
                  </div>
                </div>

                <div className="space-y-3 text-sm">
                  <div className="flex justify-between items-center">
                    <div className="flex items-center text-gray-500">
                      <TrendingUp className="w-4 h-4 mr-2" />
                      Target
                    </div>
                    <span className="font-medium">{formatCurrency(goal.targetAmount)}</span>
                  </div>
                  <div className="flex justify-between items-center">
                    <div className="flex items-center text-gray-500">
                      <Target className="w-4 h-4 mr-2" />
                      Current
                    </div>
                    <span className="font-medium">{formatCurrency(goal.currentAmount)}</span>
                  </div>
                  <div className="flex justify-between items-center">
                    <div className="flex items-center text-gray-500">
                      <Calendar className="w-4 h-4 mr-2" />
                      Target Date
                    </div>
                    <span className="font-medium">{formatDate(goal.targetDate)}</span>
                  </div>
                  {goal.monthlyContribution && (
                    <div className="flex justify-between">
                      <span className="text-gray-500">Monthly Contribution</span>
                      <span className="font-medium">{formatCurrency(goal.monthlyContribution)}</span>
                    </div>
                  )}
                </div>

                {goal.description && (
                  <p className="text-sm text-gray-600 mt-4 pt-4 border-t border-gray-200">
                    {goal.description}
                  </p>
                )}
              </div>
            )
          })}
        </div>
      ) : (
        <div className="card text-center py-12">
          <Target className="w-12 h-12 text-gray-400 mx-auto mb-4" />
          <p className="text-gray-500 mb-4">No goals found</p>
          <button className="btn-primary">Create Your First Goal</button>
        </div>
      )}
    </div>
  )
}

export default Goals
