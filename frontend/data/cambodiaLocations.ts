import type { AppLocale } from '~/stores/locale'

export interface CambodiaPlace {
  km: string
  en: string
  aliases?: string[]
}

/**
 * Offline Cambodia Gazetteer: all 25 provinces/capital + Phnom Penh Khans
 * + major provincial cities & districts (Khmer & English).
 */
export const CAMBODIA_PLACES: CambodiaPlace[] = [
  // Capital & 24 Provinces
  { km: 'ភ្នំពេញ', en: 'Phnom Penh', aliases: ['pp'] },
  { km: 'ស្វាយរៀង', en: 'Svay Rieng', aliases: ['SvayRiang', 'Svay Riang', 'svr'] },
  { km: 'កណ្តាល', en: 'Kandal' },
  { km: 'ព្រៃវែង', en: 'Prey Veng', aliases: ['pv'] },
  { km: 'កំពង់ចាម', en: 'Kampong Cham', aliases: ['kc'] },
  { km: 'ត្បូងឃ្មុំ', en: 'Tboung Khmum' },
  { km: 'សៀមរាប', en: 'Siem Reap', aliases: ['sr'] },
  { km: 'បាត់ដំបង', en: 'Battambang', aliases: ['btb'] },
  { km: 'តាកែវ', en: 'Takeo' },
  { km: 'កំពង់ស្ពឺ', en: 'Kampong Speu' },
  { km: 'កំពង់ឆ្នាំង', en: 'Kampong Chhnang' },
  { km: 'កំពង់ធំ', en: 'Kampong Thom' },
  { km: 'កំពត', en: 'Kampot' },
  { km: 'កែប', en: 'Kep' },
  { km: 'ព្រះសីហនុ', en: 'Preah Sihanouk', aliases: ['Sihanoukville', 'SHV', 'កំពង់សោម'] },
  { km: 'កោះកុង', en: 'Koh Kong' },
  { km: 'ពោធិ៍សាត់', en: 'Pursat' },
  { km: 'បន្ទាយមានជ័យ', en: 'Banteay Meanchey', aliases: ['Poipet', 'ប៉ោយប៉ែត'] },
  { km: 'ប៉ៃលិន', en: 'Pailin' },
  { km: 'ឧត្តរមានជ័យ', en: 'Oddar Meanchey' },
  { km: 'ព្រះវិហារ', en: 'Preah Vihear' },
  { km: 'ក្រចេះ', en: 'Kratie' },
  { km: 'ស្ទឹងត្រែង', en: 'Stung Treng' },
  { km: 'មណ្ឌលគិរី', en: 'Mondulkiri' },
  { km: 'រតនគិរី', en: 'Ratanakiri' },

  // Phnom Penh 14 Khans
  { km: 'ខណ្ឌចំការមន, ភ្នំពេញ', en: 'Chamkar Mon, Phnom Penh' },
  { km: 'ខណ្ឌដូនពេញ, ភ្នំពេញ', en: 'Daun Penh, Phnom Penh' },
  { km: 'ខណ្ឌ៧មករា, ភ្នំពេញ', en: '7 Makara, Phnom Penh' },
  { km: 'ខណ្ឌទួលគោក, ភ្នំពេញ', en: 'Tuol Kouk, Phnom Penh', aliases: ['TK'] },
  { km: 'ខណ្ឌដង្កោ, ភ្នំពេញ', en: 'Dangkao, Phnom Penh' },
  { km: 'ខណ្ឌមានជ័យ, ភ្នំពេញ', en: 'Mean Chey, Phnom Penh' },
  { km: 'ខណ្ឌឫស្សីកែវ, ភ្នំពេញ', en: 'Russey Keo, Phnom Penh' },
  { km: 'ខណ្ឌសែនសុខ, ភ្នំពេញ', en: 'Sen Sok, Phnom Penh' },
  { km: 'ខណ្ឌពោធិ៍សែនជ័យ, ភ្នំពេញ', en: 'Por Senchey, Phnom Penh' },
  { km: 'ខណ្ឌជ្រោយចង្វារ, ភ្នំពេញ', en: 'Chroy Changvar, Phnom Penh' },
  { km: 'ខណ្ឌព្រែកព្នៅ, ភ្នំពេញ', en: 'Prek Pnov, Phnom Penh' },
  { km: 'ខណ្ឌច្បារអំពៅ, ភ្នំពេញ', en: 'Chbar Ampov, Phnom Penh' },
  { km: 'ខណ្ឌបឹងកេងកង, ភ្នំពេញ', en: 'Boeng Keng Kang, Phnom Penh', aliases: ['BKK'] },
  { km: 'ខណ្ឌកំបូល, ភ្នំពេញ', en: 'Kamboul, Phnom Penh' },

  // Kandal Districts & Municipalities
  { km: 'ក្រុងតាខ្មៅ, កណ្តាល', en: 'Ta Khmau, Kandal' },
  { km: 'ស្រុកកណ្តាលស្ទឹង, កណ្តាល', en: 'Kandal Stueng, Kandal' },
  { km: 'ស្រុកកៀនស្វាយ, កណ្តាល', en: 'Kien Svay, Kandal' },
  { km: 'ស្រុកខ្សាច់កណ្តាល, កណ្តាល', en: 'Khsach Kandal, Kandal' },
  { km: 'ស្រុកកោះធំ, កណ្តាល', en: 'Kaoh Thum, Kandal' },
  { km: 'ស្រុកលើកដែក, កណ្តាល', en: 'Leuk Daek, Kandal' },
  { km: 'ស្រុកល្វាឯម, កណ្តាល', en: 'Lvea Aem, Kandal' },
  { km: 'ស្រុកមុខកំពូល, កណ្តាល', en: 'Mukh Kampul, Kandal' },
  { km: 'ស្រុកអង្គស្នួល, កណ្តាល', en: 'Angk Snuol, Kandal' },
  { km: 'ស្រុកពញាឮ, កណ្តាល', en: 'Ponhea Lueu, Kandal' },
  { km: 'ស្រុកស្អាង, កណ្តាល', en: 'S\'ang, Kandal' },

  // Prey Veng Districts & Municipality
  { km: 'ក្រុងព្រៃវែង, ព្រៃវែង', en: 'Prey Veng City, Prey Veng' },
  { km: 'ស្រុកបាភ្នំ, ព្រៃវែង', en: 'Ba Phnum, Prey Veng' },
  { km: 'ស្រុកកំចាយមារ, ព្រៃវែង', en: 'Kamchay Mear, Prey Veng' },
  { km: 'ស្រុកកំពង់ត្របែក, ព្រៃវែង', en: 'Kampong Trabaek, Prey Veng' },
  { km: 'ស្រុកកញ្ជ្រៀច, ព្រៃវែង', en: 'Kanhchriech, Prey Veng' },
  { km: 'ស្រុកមេសាង, ព្រៃវែង', en: 'Me Sang, Prey Veng' },
  { km: 'ស្រុកពាមជរ, ព្រៃវែង', en: 'Peam Chor, Prey Veng' },
  { km: 'ស្រុកពាមរក៍, ព្រៃវែង', en: 'Peam Ro, Prey Veng', aliases: ['Neak Loeung', 'អ្នកលឿង'] },
  { km: 'ស្រុកពារាំង, ព្រៃវែង', en: 'Pea Reang, Prey Veng' },
  { km: 'ស្រុកព្រះស្តេច, ព្រៃវែង', en: 'Preah Sdach, Prey Veng' },
  { km: 'ស្រុកពោធិ៍រៀង, ព្រៃវែង', en: 'Pou Rieng, Prey Veng' },
  { km: 'ស្រុកស៊ីធរកណ្តាល, ព្រៃវែង', en: 'Sithor Kandal, Prey Veng' },
  { km: 'ស្រុកស្វាយអន្ទរ, ព្រៃវែង', en: 'Svay Antor, Prey Veng' },

  // Svay Rieng Municipalities & Districts (all 8)
  { km: 'ក្រុងស្វាយរៀង, ស្វាយរៀង', en: 'Svay Rieng City, Svay Rieng', aliases: ['SvayRiang', 'Svay Riang'] },
  { km: 'ក្រុងបាវិត, ស្វាយរៀង', en: 'Bavet City, Svay Rieng', aliases: ['SvayRiang', 'Bavet'] },
  { km: 'ស្រុកចន្ទ្រា, ស្វាយរៀង', en: 'Chantrea, Svay Rieng', aliases: ['SvayRiang'] },
  { km: 'ស្រុកកំពង់រោទិ៍, ស្វាយរៀង', en: 'Kampong Rou, Svay Rieng', aliases: ['SvayRiang'] },
  { km: 'ស្រុករំដួល, ស្វាយរៀង', en: 'Rumduol, Svay Rieng', aliases: ['SvayRiang'] },
  { km: 'ស្រុករមាសហែក, ស្វាយរៀង', en: 'Romeas Haek, Svay Rieng', aliases: ['SvayRiang'] },
  { km: 'ស្រុកស្វាយជ្រំ, ស្វាយរៀង', en: 'Svay Chrum, Svay Rieng', aliases: ['SvayRiang'] },
  { km: 'ស្រុកស្វាយទាប, ស្វាយរៀង', en: 'Svay Teab, Svay Rieng', aliases: ['SvayRiang'] },

  // Major Towns & Districts across Cambodia
  { km: 'ក្រុងសៀមរាប, សៀមរាប', en: 'Siem Reap City, Siem Reap' },
  { km: 'ក្រុងបាត់ដំបង, បាត់ដំបង', en: 'Battambang City, Battambang' },
  { km: 'ក្រុងកំពង់ចាម, កំពង់ចាម', en: 'Kampong Cham City, Kampong Cham' },
  { km: 'ស្រុកស្គន់, កំពង់ចាម', en: 'Skun, Kampong Cham' },
  { km: 'ក្រុងសួង, ត្បូងឃ្មុំ', en: 'Suong, Tboung Khmum' },
  { km: 'ក្រុងដូនកែវ, តាកែវ', en: 'Doun Kaev, Takeo' },
  { km: 'ស្រុកបាទី, តាកែវ', en: 'Bati, Takeo' },
  { km: 'ស្រុកត្រាំកក់, តាកែវ', en: 'Tram Kak, Takeo' },
  { km: 'ក្រុងច្បារមន, កំពង់ស្ពឺ', en: 'Chbar Mon, Kampong Speu' },
  { km: 'ស្រុកឧដុង្គ, កំពង់ស្ពឺ', en: 'Odongk, Kampong Speu' },
  { km: 'ក្រុងកំពង់ឆ្នាំង, កំពង់ឆ្នាំង', en: 'Kampong Chhnang City' },
  { km: 'ក្រុងស្ទឹងសែន, កំពង់ធំ', en: 'Stueng Saen, Kampong Thom' },
  { km: 'ក្រុងកំពត, កំពត', en: 'Kampot City, Kampot' },
  { km: 'ក្រុងព្រះសីហនុ, ព្រះសីហនុ', en: 'Sihanoukville, Preah Sihanouk' },
  { km: 'ក្រុងប៉ោយប៉ែត, បន្ទាយមានជ័យ', en: 'Poipet, Banteay Meanchey' },
  { km: 'ក្រុងសិរីសោភ័ណ, បន្ទាយមានជ័យ', en: 'Serei Saophoan, Banteay Meanchey' },
  { km: 'ក្រុងពោធិ៍សាត់, ពោធិ៍សាត់', en: 'Pursat City, Pursat' },
]

export function filterCambodiaLocations(query: string, locale: AppLocale, limit = 12): string[] {
  const q = query.trim().toLowerCase()
  const matched = q
    ? CAMBODIA_PLACES.filter((place) => {
        if (place.km.toLowerCase().includes(q)) return true
        if (place.en.toLowerCase().includes(q)) return true
        if (place.aliases?.some((a) => a.toLowerCase().includes(q))) return true
        return false
      })
    : CAMBODIA_PLACES.slice(0, limit)

  return matched.slice(0, limit).map((place) => (locale === 'km' ? place.km : place.en))
}
