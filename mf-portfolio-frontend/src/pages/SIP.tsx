import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import type { SIP } from '../lib/types'
import { Play, Pause, X, Plus } from 'lucide-react'

const SIP = () => {
  const { data: sips, isLoading } = useQuery({
    queryKey: ['sips'],
    queryFn: async () => {
      const response = await api.get('/sips')
      return response.data.data as SIP[]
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
      case 'ACTIVE':
        return 'bg-green-100 text-green-800'
      case 'PAUSED':
        return 'bg-yellow-100 text-yellow-800'
      case 'COMPLETED':
        return 'bg-blue-100 text-blue-800'
      case 'CANCELLED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Systematic Investment Plans</h1>
        <button className="btn-primary flex items-center">
          <Plus className="w-5 h-5 mr-2" />
          New SIP
        </button>
      </div>

      {isLoading ? (
        <div className="text-center py-8">Loading SIPs...</div>
      ) : sips && sips.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {sips.map((sip) => (
            <div key={sip.id} className="card">
              <div className="flex justify-between items-start mb-4">
                <div>
                  <h3 className="font-semibold text-gray-900">{sip.name}</h3>
                  <p className="text-sm text-gray-500">{sip.fundName}</p>
                </div>
                <span className={`px-2 py-1 rounded-full text-xs font-medium ${getStatusColor(sip.status)}`}>
                  {sip.status}
                </span>
              </div>
              <div className="space-y-3 text-sm">
                <div className="flex justify-between">
                  <span className="text-gray-500">Amount</span>
                  <span className="font-medium">{formatCurrency(sip.amount)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Frequency</span>
                  <span className="font-medium">{sip.frequency}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Start Date</span>
                  <span className="font-medium">{formatDate(sip.startDate)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Next Installment</span>
                  <span className="font-medium">{formatDate(sip.nextInstallmentDate)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Total Invested</span>
                  <span className="font-medium">{formatCurrency(sip.totalInvested)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Installments</span>
                  <span className="font-medium">{sip.installmentsCompleted}</span>
                </div>
              </div>
              <div className="flex gap-2 mt-4">
                {sip.status === 'ACTIVE' && (
                  <button className="flex-1 btn-secondary flex items-center justify-center">
                    <Pause className="w-4 h-4 mr-2" />
                    Pause
                  </button>
                )}
                {sip.status === 'PAUSED' && (
                  <button className="flex-1 btn-secondary flex items-center justify-center">
                    <Play className="w-4 h-4 mr-2" />
                    Resume
                  </button>
                )}
                <button className="flex-1 bg-red-100 text-red-700 px-4 py-2 rounded-lg hover:bg-red-200 transition-colors flex items-center justify-center">
                  <X className="w-4 h-4 mr-2" />
                  Cancel
                </button>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="card text-center py-12">
          <p className="text-gray-500 mb-4">No SIPs found</p>
          <button className="btn-primary">Create Your First SIP</button>
        </div>
      )}
    </div>
  )
}

export default SIP
