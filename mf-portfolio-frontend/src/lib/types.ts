export interface User {
  id: number
  email: string
  firstName: string
  lastName: string
  role: string
}

export interface Fund {
  id: number
  schemeCode: string
  name: string
  schemeName: string
  category: string
  subCategory: string
  amc: string
  nav: number
  navDate: string
  expenseRatio: number
  exitLoad: number
  exitLoadDays: number
  minInvestment: number
  minSip: number
  sipFrequency: string
  riskLevel: string
  fundType: string
  description: string
  returns1y: number
  returns3y: number
  returns5y: number
}

export interface Portfolio {
  id: number
  fundId: number
  fundName: string
  schemeCode: string
  category: string
  unitsHeld: number
  averageCost: number
  currentValue: number
  investedAmount: number
  profitLoss: number
  profitLossPercentage: number
  lastUpdated: string
  isWatchlist: boolean
}

export interface Transaction {
  id: number
  fundId: number
  fundName: string
  transactionType: 'PURCHASE' | 'REDEEM' | 'SIP_SWITCH' | 'DIVIDEND_REINVEST' | 'DIVIDEND_PAYOUT'
  transactionDate: string
  units: number
  nav: number
  amount: number
  stt: number
  notes: string
}

export interface SIP {
  id: number
  fundId: number
  fundName: string
  name: string
  amount: number
  frequency: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'QUARTERLY'
  startDate: string
  endDate: string
  sipDay: number
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'CANCELLED'
  totalInvested: number
  totalUnits: number
  nextInstallmentDate: string
  installmentsCompleted: number
  autoDebit: boolean
}

export interface Goal {
  id: number
  name: string
  description: string
  targetAmount: number
  currentAmount: number
  targetDate: string
  goalType: 'RETIREMENT' | 'EDUCATION' | 'HOME' | 'VACATION' | 'EMERGENCY_FUND' | 'WEALTH_CREATION' | 'TAX_SAVING' | 'OTHER'
  status: 'IN_PROGRESS' | 'ACHIEVED' | 'DELAYED' | 'CANCELLED'
  expectedReturn: number
  monthlyContribution: number
  isAchieved: boolean
  achievedDate: string
  icon: string
  color: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  token: string
  refreshToken: string
  tokenType: string
  email: string
  firstName: string
  lastName: string
  role: string
}

export interface RegisterRequest {
  email: string
  password: string
  firstName: string
  lastName?: string
  phoneNumber?: string
}
