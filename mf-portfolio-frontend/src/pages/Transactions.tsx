import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import api from '../lib/api'
import type { Transaction } from '../lib/types'
import { Filter } from 'lucide-react'

const Transactions = () => {
  const [filter, setFilter] = useState<'ALL' | 'PURCHASE' | 'REDEEM'>('ALL')

  const { data: transactions, isLoading } = useQuery({
    queryKey: ['transactions', filter],
    queryFn: async () => {
      const response = await api.get('/transactions')
      let data = response.data.data as Transaction[]
      if (filter !== 'ALL') {
        data = data.filter((t) => t.transactionType === filter)
      }
      return data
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

  const getTransactionTypeColor = (type: string) => {
    switch (type) {
      case 'PURCHASE':
      case 'SIP_SWITCH':
      case 'DIVIDEND_REINVEST':
        return 'bg-green-100 text-green-800'
      case 'REDEEM':
        return 'bg-red-100 text-red-800'
      case 'DIVIDEND_PAYOUT':
        return 'bg-blue-100 text-blue-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Transactions</h1>

      <div className="card mb-6">
        <div className="flex items-center gap-4">
          <Filter className="w-5 h-5 text-gray-400" />
          <div className="flex gap-2">
            {(['ALL', 'PURCHASE', 'REDEEM'] as const).map((type) => (
              <button
                key={type}
                onClick={() => setFilter(type)}
                className={`px-4 py-2 rounded-lg font-medium transition-colors ${
                  filter === type
                    ? 'bg-primary-600 text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                }`}
              >
                {type}
              </button>
            ))}
          </div>
        </div>
      </div>

      {isLoading ? (
        <div className="text-center py-8">Loading transactions...</div>
      ) : transactions && transactions.length > 0 ? (
        <div className="card">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 font-semibold text-gray-900">Date</th>
                  <th className="text-left py-3 px-4 font-semibold text-gray-900">Fund</th>
                  <th className="text-left py-3 px-4 font-semibold text-gray-900">Type</th>
                  <th className="text-right py-3 px-4 font-semibold text-gray-900">Units</th>
                  <th className="text-right py-3 px-4 font-semibold text-gray-900">NAV</th>
                  <th className="text-right py-3 px-4 font-semibold text-gray-900">Amount</th>
                </tr>
              </thead>
              <tbody>
                {transactions.map((transaction) => (
                  <tr key={transaction.id} className="border-b border-gray-100 hover:bg-gray-50">
                    <td className="py-3 px-4 text-sm text-gray-600">{formatDate(transaction.transactionDate)}</td>
                    <td className="py-3 px-4">
                      <div>
                        <p className="font-medium text-gray-900">{transaction.fundName}</p>
                        <p className="text-xs text-gray-500">{transaction.fundId}</p>
                      </div>
                    </td>
                    <td className="py-3 px-4">
                      <span className={`px-2 py-1 rounded-full text-xs font-medium ${getTransactionTypeColor(transaction.transactionType)}`}>
                        {transaction.transactionType.replace('_', ' ')}
                      </span>
                    </td>
                    <td className="py-3 px-4 text-right text-sm text-gray-900">{transaction.units.toFixed(4)}</td>
                    <td className="py-3 px-4 text-right text-sm text-gray-900">{formatCurrency(transaction.nav)}</td>
                    <td className="py-3 px-4 text-right font-medium text-gray-900">{formatCurrency(transaction.amount)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      ) : (
        <div className="text-center py-8 text-gray-500">No transactions found</div>
      )}
    </div>
  )
}

export default Transactions
