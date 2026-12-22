import {createContext, useEffect, useState } from 'react'

export const vocabAddContext = createContext(null);

function VocabAddProvider({children}) {
    let [isVocabAddActive, setVocabAddActive] = useState(false);
    
    function vocabAddActive(){
        setVocabAddActive(pref => !pref);
    }
    
    useEffect(()=>{
        console.log(isVocabAddActive)
    },[isVocabAddActive])

  return (
    <vocabAddContext.Provider value={{isVocabAddActive,vocabAddActive}}>
        {children}
    </vocabAddContext.Provider>
  )
}

export default VocabAddProvider