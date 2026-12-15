// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'हिन्दी',
  htmlLang: 'hi',
  trail: 'मैनुअल',
  chaptersLabel: 'अध्याय',
  languagesLabel: 'भाषाएँ',
  hubTitle: 'Micropolis मैनुअल',
  hubDescription:
    'Micropolis के लिए एक छोटी शुरुआती गाइड: पहले कदम, नियंत्रण, शहर के सिमुलेशन के नियम, खतरे, सुझाव और श्रेय, जिन्हें खेल के कोड से मिलाकर जाँचा गया है।',
  chapters: {
    'getting-started': {
      title: 'शुरुआत करें',
      summary: 'इंस्टॉल करें, शहर बसाएँ या खोलें, कठिनाई चुनें और अपना पहला कस्बा बनाएँ।',
      description: 'Micropolis इंस्टॉल करें, शहर बसाएँ या खोलें, कठिनाई चुनें और दस मिनट में अपना पहला कस्बा बनाएँ।',
    },
    controls: {
      title: 'नियंत्रण और इंटरफ़ेस',
      summary: 'माउस, कीबोर्ड, खेल की विंडो और उन्हें पढ़ने का तरीका।',
      description:
        'Micropolis के माउस और कीबोर्ड नियंत्रण, और मुख्य विंडो, माँग संकेतक, मिनी मैप, बजट, मूल्यांकन और ग्राफ़ का दौरा।',
    },
    mechanics: {
      title: 'लक्ष्य और मूल नियम',
      summary: 'क्षेत्र, बिजली, सड़कें, सेवाएँ, पैसा, मूल्यांकन और हर औज़ार की लागत।',
      description:
        'Micropolis का शहर कैसे चलता है: लक्ष्य, क्षेत्र और माँग, बिजली, सड़कें, सेवाएँ, कर और बजट, मूल्यांकन, शहर की श्रेणियाँ और हर औज़ार की लागत। खेल के कोड से मिलाकर जाँचा गया।',
    },
    world: {
      title: 'दुनिया और उसके खतरे',
      summary: 'भूभाग, भूमि मूल्य, प्रदूषण, अपराध, यातायात, आग, आपदाएँ और परिदृश्य।',
      description:
        'Micropolis का भूभाग, भूमि मूल्य, प्रदूषण, अपराध, यातायात, आग और आपदाएँ, और हर परिदृश्य में क्या होता है। खेल के कोड से मिलाकर जाँचा गया।',
    },
    tips: {
      title: 'सुझाव, अक्सर पूछे जाने वाले प्रश्न और श्रेय',
      summary: 'शुरुआती सुझाव, समस्या-समाधान, उत्तर, सहायता और श्रेय।',
      description:
        'Micropolis के शुरुआती सुझाव, आम सवालों के जवाब, शहर बिगड़ने पर क्या करें, मदद कहाँ मिलेगी और खेल किसने बनाया।',
    },
  },
};
