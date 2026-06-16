export interface Survivor {
  id: string
  name: string
  role: string
  roleDisplayName: string
  trait: string
  stamina: number
  intelligence: number
  combat: number
  effectiveStamina: number
  effectiveCombat: number
  health: number
  maxHealth: number
  infectionStage: string
  infectionDescription: string
  alive: boolean
  inDorm: boolean
  statusMessage: string
  hungerDays: number
  thirstDays: number
  hungerStatus: string
  thirstStatus: string
}

export interface ResourceStock {
  food: number
  water: number
  medicine: number
  bandage: number
  battery: number
  toolbox: number
  parts: number
  gasoline: number
  maxCapacity: number
}

export interface RationPlan {
  foodRecipientIds: string[]
  waterRecipientIds: string[]
  medicineRecipientIds: string[]
}

export interface CampusLocation {
  id: string
  name: string
  trait: string
  danger: number
  searchDays: number
}

export interface DormEvent {
  id: string
  title: string
  description: string
  choices: string[]
}

export interface ExplorationPlan {
  actionType: 'CAMPUS_SEARCH' | 'DORM_CLEARING'
  survivorId: string
  location: string
  carriedItems: string[]
}

export interface PageSubmit {
  ration?: RationPlan
  exploration?: ExplorationPlan
  eventChoiceIndex?: number
}

export interface Expedition {
  survivorId: string
  survivorName: string
  role: string
  roleDisplayName: string
  actionType: 'CAMPUS_SEARCH' | 'DORM_CLEARING'
  locationName: string
  clearingRoomNumber: number | null
  daysRemaining: number
  totalDays: number
  carriedItems: string[]
}

export interface PendingRecruit {
  id: string
  source: string
  survivor: Survivor
}

export interface DormRoom {
  floor: number
  roomNumber: number
  roomLabel: string
  clearingProgress: number
  unlocked: boolean
}

export interface GameState {
  gameId: string
  day: number
  maxDays: number
  bookPage: number
  bookPageName: string
  bookPageDescription: string
  phase: string
  phaseDisplayName: string
  phaseDescription: string
  survivors: Survivor[]
  resources: ResourceStock
  narrative: string
  gameOver: boolean
  ending: string | null
  coreTheme: string
  settlementLogs: string[]
  explorationLogs: string[]
  eventLogs: string[]
  resourceWarnings: string[]
  dailyFoodNeed: number
  dailyWaterNeed: number
  foodRecipients: string[]
  waterRecipients: string[]
  medicineRecipients: string[]
  needsRationAssignment: boolean
  currentEvent: DormEvent | null
  eventResolved: boolean
  locations: CampusLocation[]
  activeExpedition: Expedition | null
  activeExpeditions: Expedition[]
  pendingRecruits: PendingRecruit[]
  dormRooms: DormRoom[]
  dormCapacity: number
  dormOccupancy: number
  unlockedDormRooms: number
  currentFloor: number
  backgroundImage: string
}

export const BOOK_PAGES = [
  { num: 1, key: 'SETTLEMENT', label: '昨日结算' },
  { num: 2, key: 'RATION', label: '口粮分配' },
  { num: 3, key: 'EXPLORATION', label: '外出搜刮' },
  { num: 4, key: 'EVENT', label: '宿舍事件' },
] as const

export const ROLE_ICONS: Record<string, string> = {
  PROGRAMMER: '💻',
  ATHLETE: '🏃',
  SCHOLAR: '📚',
  SOCIALITE: '🗣️',
}

export const CARRY_ITEMS = [
  { key: 'battery', label: '电池', icon: '🔋' },
  { key: 'toolbox', label: '工具箱', icon: '🧰' },
  { key: 'medicine', label: '药品', icon: '💊' },
  { key: 'bandage', label: '绷带', icon: '🩹' },
] as const
