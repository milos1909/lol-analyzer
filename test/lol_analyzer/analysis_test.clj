(ns lol-analyzer.analysis-test
  (:require [midje.sweet :refer :all]
            [lol-analyzer.analysis :as analysis]))

(def matchup-test-data
  [{:info
    {:participants
     [{:puuid "player-1" :championId 268
       :championName "Azir" :teamPosition "MIDDLE"
       :teamId 100 :win true}
      {:puuid "enemy-1" :championName "Ahri"
       :teamPosition "MIDDLE" :teamId 200 :win false}]}}

   {:info
    {:participants
     [{:puuid "player-1" :championId 268
       :championName "Azir" :teamPosition "MIDDLE"
       :teamId 100 :win false}
      {:puuid "enemy-2" :championName "Ahri"
       :teamPosition "MIDDLE" :teamId 200 :win true}]}}

   {:info
    {:participants
     [{:puuid "player-1" :championId 268
       :championName "Azir" :teamPosition "TOP"
       :teamId 100 :win true}
      {:puuid "enemy-3" :championName "Garen"
       :teamPosition "TOP" :teamId 200 :win false}]}}

   {:info
    {:participants
     [{:puuid "player-1" :championId 103
       :championName "Ahri" :teamPosition "MIDDLE"
       :teamId 100 :win true}
      {:puuid "enemy-4" :championName "LeBlanc"
       :teamPosition "MIDDLE" :teamId 200 :win false}]}}])

(def grouped-test-data
  (analysis/group-matchups matchup-test-data "player-1" 268))

(fact "calculate-champion-win-rate calculates the correct win rate of a specific champion"
      (analysis/calculate-champion-win-rate
        [{:championId 268 :win true}
         {:championId 268 :win false}
         {:championId 268 :win true}
         {:championId 268 :win false}
         {:championId 103 :win true}]
        268)
      => 50.0)

(fact "calculate-champion-win-rate returns 100 when all games are won"
      (analysis/calculate-champion-win-rate
        [{:championId 268 :win true}
         {:championId 268 :win true}]
        268)
      => 100.0)

(fact "calculate-champion-win-rate returns 0 when no games are won"
      (analysis/calculate-champion-win-rate
        [{:championId 268 :win false}
         {:championId 268 :win false}]
        268)
      => 0.0)

(fact "group-matchups groups original matches by position and opponent"
      (analysis/group-matchups matchup-test-data "player-1" 268)
      =>
      {"MIDDLE"
       {"Ahri"
        [(nth matchup-test-data 0)
         (nth matchup-test-data 1)]}

       "TOP"
       {"Garen"
        [(nth matchup-test-data 2)]}})



(fact "calculates matchup statistics correctly"
      (analysis/calculate-matchup-stats matchup-test-data "player-1")
      =>
      {:games 4
       :wins 3
       :losses 1
       :win-rate 75.0})


(fact "returns zero win rate when all games are lost"
      (analysis/calculate-matchup-stats
        [(nth matchup-test-data 1)]
        "player-1")
      =>
      {:games 1
       :wins 0
       :losses 1
       :win-rate 0.0})


(fact "returns 100 percent win rate when all games are won"
      (analysis/calculate-matchup-stats
        [(nth matchup-test-data 0)
         (nth matchup-test-data 2)]
        "player-1")
      =>
      {:games 2
       :wins 2
       :losses 0
       :win-rate 100.0})


(fact "calculates statistics for all matchups"
      (analysis/calculate-all-matchup-stats grouped-test-data "player-1")
      =>
      {"MIDDLE"
       {"Ahri"
        {:games 2 :wins 1 :losses 1 :win-rate 50.0}}

       "TOP"
       {"Garen"
        {:games 2 :wins 2 :losses 0 :win-rate 100.0}}})


(fact "gets statistics for all matchups"
      (analysis/get-all-matchup-stats matchup-test-data "player-1" 268)
      =>
      {"MIDDLE"
       {"Ahri"
        {:games 2 :wins 1 :losses 1 :win-rate 50.0}}

       "TOP"
       {"Garen"
        {:games 1 :wins 1 :losses 0 :win-rate 100.0}}})

(fact "returns matching original matches"
      (analysis/get-matchup
        matchup-test-data
        "player-1"
        "Azir"
        "Ahri")
      => (take 2 matchup-test-data))

(fact "returns empty collection when matchup doesn't exist"
      (analysis/get-matchup
        matchup-test-data
        "player-1"
        "Azir"
        "LeBlanc")
      => empty?)



