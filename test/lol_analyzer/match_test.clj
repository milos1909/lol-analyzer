(ns lol-analyzer.match-test
  (:require [lol-analyzer.match :as match]
            [midje.sweet :refer :all]))

(def test-match
  {:info
   {:participants
    [{:puuid "player-1"
      :championName "Azir"
      :teamPosition "MIDDLE"
      :teamId 100
      :win true
      :perks
      {:statPerks {:defense 5011
                   :flex 5008
                   :offense 5005}
       :styles
       [{:description "primaryStyle"
         :style 8000
         :selections
         [{:perk 8005 :var1 1490 :var2 1490 :var3 0}
          {:perk 8009 :var1 1386 :var2 0 :var3 0}
          {:perk 9104 :var1 16 :var2 0 :var3 0}
          {:perk 8017 :var1 1464 :var2 0 :var3 0}]}
        {:description "subStyle"
         :style 8200
         :selections
         [{:perk 8237 :var1 690 :var2 0 :var3 0}
          {:perk 8226 :var1 250 :var2 582 :var3 0}]}]}}

     {:puuid "player-2"
      :championName "Ahri"
      :teamPosition "MIDDLE"
      :teamId 200
      :win false}

     {:puuid "player-3"
      :championName "Jinx"
      :teamPosition "BOTTOM"
      :teamId 200
      :win false}]}})

(fact "extract-player-stats finds the correct player"
      (match/extract-player-stats test-match "player-1")
      =>
      {:puuid "player-1"
       :championName "Azir"
       :teamPosition "MIDDLE"
       :teamId 100
       :win true
       :perks
       {:statPerks {:defense 5011
                    :flex 5008
                    :offense 5005}
        :styles
        [{:description "primaryStyle"
          :style 8000
          :selections
          [{:perk 8005 :var1 1490 :var2 1490 :var3 0}
           {:perk 8009 :var1 1386 :var2 0 :var3 0}
           {:perk 9104 :var1 16 :var2 0 :var3 0}
           {:perk 8017 :var1 1464 :var2 0 :var3 0}]}
         {:description "subStyle"
          :style 8200
          :selections
          [{:perk 8237 :var1 690 :var2 0 :var3 0}
           {:perk 8226 :var1 250 :var2 582 :var3 0}]}]}})

(fact "extract-player-stats returns nil when player is not found"
      (match/extract-player-stats test-match "unknown-player")
      =>
      nil)

(fact "extract-lane-opponent finds the enemy in the same lane"
      (match/extract-lane-opponent test-match "player-1")
      =>
      {:puuid "player-2"
       :championName "Ahri"
       :teamPosition "MIDDLE"
       :teamId 200
       :win false})

(fact "extracts player runes"
      (match/extract-player-runes test-match "player-1") =>
      {:primary-tree 8000
       :secondary-tree 8200
       :primary-runes
       [{:perk 8005 :var1 1490 :var2 1490 :var3 0}
        {:perk 8009 :var1 1386 :var2 0 :var3 0}
        {:perk 9104 :var1 16 :var2 0 :var3 0}
        {:perk 8017 :var1 1464 :var2 0 :var3 0}]
       :secondary-runes
       [{:perk 8237 :var1 690 :var2 0 :var3 0}
        {:perk 8226 :var1 250 :var2 582 :var3 0}]
       :stat-perks
       {:defense 5011
        :flex 5008
        :offense 5005}})