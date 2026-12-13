const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
class Element {
 constructor(tag='div'){this.children=[];this.tag=tag;this.textContent='';this.value='';this.style={};}
 append(...xs){this.children.push(...xs)} replaceChildren(...xs){this.children=xs}
 setAttribute(k,v){this[k]=v} addEventListener(k,v){this[k]=v}
 querySelector(){return this.children.find(x=>/^(row|card)$/.test(x.className))}
}
const html=fs.readFileSync('src/main/resources/local-progress-dashboard.html','utf8');
const catalog=html.match(/<script id="game-catalog" type="application\/json">([^\n]*)<\/script>/)[1];
const js=html.match(/<script>([\s\S]+)<\/script>/)[1];
const digest=require("node:crypto").createHash("sha256").update(js.replace(/\r\n?/g,"\n")).digest("base64");
assert.ok(html.includes("script-src 'sha256-"+digest+"'"));
const base={schema_version:1,character:"Demo Main",exported_at_utc:"2026-11-20T21:00:00Z",quest_points:302,
 quests:{"Song of the Elves":"NOT_STARTED","The Fremennik Trials":"FINISHED","Lunar Diplomacy":"IN_PROGRESS","Beneath Cursed Sands":"NOT_STARTED","Contact!":"NOT_STARTED","Secrets of the North":"NOT_STARTED"},
 skills:{FISHING:{level:40,xp:40000},AGILITY:{level:65,xp:430000},MINING:{level:72,xp:850000}},
 diary_tiers_complete:{Ardougne:{easy:true,medium:true,hard:false,elite:false}},combat_achievements_complete:["Done"],
 combat_achievement_tasks:[{name:"Done",tier:"Easy",complete:true},{name:"Context fixture",tier:"Master",complete:false}],
 kill_counts_seen_in_game_messages:{"Royal Titans":9},kill_counts_game:{Vorkath:28,Zulrah:117},
 kill_counts_local_cache:{"Vorkath":11,"Gauntlet":0,"Corrupted Hunllef":7,"Tombs of Amascut Expert Mode":16,"Tombs of Amascut Entry Mode":4,"Tombs of Amascut":28},
 collection_pages_seen:{Zulrah:{12922:"Tanzanite fang"}},collection_items_captured:{"12922":4,"12932":1,"555555":2},collection_capture_expected:8};
const portraits=html.match(/<script type="application\/json" id="boss-portraits">([^\n]*)<\/script>/)[1];
const groups=html.match(/<script type="application\/json" id="ca-groups">([^\n]*)<\/script>/)[1];
const wikiTasks=html.match(/id="diary-tasks">([^\n]+)<\/script>/)[1];
const el={'diary-tasks':{textContent:wikiTasks},'ca-groups':{textContent:groups},'boss-portraits':{textContent:portraits},'embedded-data':{textContent:JSON.stringify(base)},'game-catalog':{textContent:catalog}};
const document={getElementById:id=>el[id]??(el[id]=new Element()),createElement:tag=>new Element(tag),addEventListener(){}};
const mockedLocalStorage=new Map();
const localStorage={getItem:k=>mockedLocalStorage.get(k)??null,setItem:(k,v)=>mockedLocalStorage.set(k,v)};
const c=vm.createContext({document,Intl,console,localStorage});const run=x=>vm.runInContext(x,c);
run(js);
const tab=name=>el.nav.children.find(n=>n.textContent===name).click();
const flatten=x=>[x.textContent,...(x.children??[]).flatMap(flatten)].join('\n');
const q=term=>{el.query.value=term;el.query.oninput();};
assert.equal(el.metrics.children[0].children[0].textContent,"302");
for(const t of ['Overview','Progression','Quests','Diaries','My Stats','Combat achievements','Bosses','Collection Log','My Path','Compare','Goal Builder']){tab(t);assert.ok(el.rows.children.length>0,t);}
tab('Quests');el.filter.value='remaining';el.filter.onchange();
const groupLabels=()=>el.rows.children.filter(n=>n.className==='quest-group').map(n=>n.children[0].textContent);
assert.deepEqual(groupLabels(),['In progress (1)','Not started (4)']);
assert.match(flatten(el.rows),/5 unfinished • 1 in progress • 4 not started • 1 complete/);
assert.ok(!el.rows.children.filter(n=>n.className==="quest-group").flatMap(n=>n.children.slice(1).map(d=>d.children[0].children[0].children[0].textContent)).includes("The Fremennik Trials"));
assert.match(flatten(el.rows),/Lunar Diplomacy/);
assert.equal(el.rows.children[1].children[1].children[1].children.at(-1).children[0].href,'https://oldschool.runescape.wiki/w/Special:Search?search=Lunar%20Diplomacy');
el.filter.value='all';el.filter.onchange();
assert.deepEqual(groupLabels(),['In progress (1)','Not started (4)','Complete (1)']);
el.filter.value='FINISHED';el.filter.onchange();assert.deepEqual(groupLabels(),['Complete (1)']);
q('nothing here');assert.match(flatten(el.rows),/No quests match/);
el.metrics.children[1].children[0].click();
assert.equal(el.filter.value,'remaining');assert.equal(el.query.value,'');
assert.deepEqual(groupLabels(),['In progress (1)','Not started (4)']);
const stateMessage=quests=>{
  const target=new Element();run('renderQuests')(target,{q:quests},()=>true,'');
  return flatten(target);
};
assert.match(stateMessage({}),/no quest statuses/);
assert.match(stateMessage({'The Fremennik Trials':'FINISHED'}),/All quests in this snapshot are complete/);
assert.equal(run('bossRows(profiles.get(active)).length'),92);
const kc=(n)=>run('bossRows(profiles.get(active)).find(r=>r.name==='+JSON.stringify(n)+')?.kc?.count');
assert.equal(kc('Vorkath'),28); assert.equal(kc('The Gauntlet'),0); assert.equal(kc('The Corrupted Gauntlet'),7);
assert.equal(kc('Tombs of Amascut: Expert Mode'),16); assert.equal(kc('Tombs of Amascut: Entry Mode'),4);
assert.equal(kc('Tombs of Amascut'),28); assert.equal(kc('King Black Dragon'),undefined);
tab("Bosses");q("zulrah");assert.match(flatten(el.rows),/117 KC/);assert.match(flatten(el.rows),/1\/4000/);
assert.equal(run('chance("1/2",2)'),0.75);assert.equal(run('chance("1/2",0)'),0);assert.equal(run('chance("Variable",16)'),null);
assert.equal(run('importHiscores({name:"Demo_Main",activities:[{name:"Wintertodt",rank:1,score:40},{name:"Giant Mole",rank:-1,score:0}]})'),1);
assert.equal(kc('Giant Mole'),undefined);assert.equal(kc('Wintertodt'),40);
assert.throws(()=>run('importHiscores({name:"Not Mine",activities:[]})'),/snapshot first/);
tab('Collection Log');q('Tanzanite fang');assert.match(flatten(el.rows),/Tanzanite fang/);
assert.equal(run('collectionRows(profiles.get(active)).find(r=>r.id===12922&&r.source==="Zulrah").status'),'obtained');
c.imported={tabs:{Bosses:{Zulrah:{isUpdated:true,items:[{id:12932,obtained:false},{id:12922,obtained:true}]},Vorkath:{isUpdated:false,items:[{id:21907,obtained:true}]}}}};
assert.match(run('importCollection("20261120T200000-collectionlog-Demo Main.json",imported)'),/collection slots/);
assert.equal(run('collectionRows(profiles.get(active)).find(r=>r.id===12932&&r.source==="Zulrah").status'),'obtained');
tab('Collection Log');q('Tanzanite fang');
assert.match(flatten(el.rows),/logged ×4/);
assert.match(flatten(el.rows),/Counts differ/);
assert.match(flatten(el.rows),/Item ID 555555/);
assert.throws(()=>run('importCollection("20261120T200000-collectionlog-Another Person.json",imported)'),/first/);
tab('Progression');q('Lunar Diplomacy');assert.match(flatten(el.rows),/The Fremennik Trials/);
const plan=JSON.parse(run('JSON.stringify(dependencyPlan("The Corrupted Gauntlet",profiles.get(active)))'));
assert.ok(plan.goals.findIndex(g=>g.title==="Song of the Elves")<plan.goals.findIndex(g=>g.title==="Clear regular Gauntlet once"));
assert.equal(plan.goals.at(-1).title,"The Corrupted Gauntlet");
assert.match(run('requirements("Secrets of the North")[3]'),/Hazeel Cult/);
assert.doesNotMatch(run('requirements("Desert Treasure II - The Fallen Empire")[3]'),/Curse of Arrav/);
assert.match(run('requirements("Beneath Cursed Sands")[3]'),/Contact!/);
run('buildPath("The Corrupted Gauntlet",profiles.get(active))');
assert.match(flatten(el.rows),/Clear regular Gauntlet once/);
c.other={...base,character:"Demo Alt",kill_counts_game:{Zulrah:3},kill_counts_local_cache:{},collection_pages_seen:{},collection_items_captured:{},collection_capture_expected:0};
run('store(parse(other))');assert.equal(kc('Zulrah'),3);assert.equal(kc('Wintertodt'),undefined);
assert.equal(run('pathList().length'),0);
assert.equal(run('collectionRows(profiles.get(active)).find(r=>r.id===12922&&r.source==="Zulrah").status'),'unknown');
c.beta={...base,profile_mode:'BETA',kill_counts_game:{Zulrah:1}};
run('store(parse(beta))');assert.equal(kc('Zulrah'),1);assert.equal(kc('Wintertodt'),undefined);
run('active="demo main"');assert.equal(kc('Zulrah'),117);assert.ok(run('pathList().length')>0);
tab('Compare');assert.match(flatten(el.rows),/Known boss counts/);
tab('Combat achievements');assert.match(flatten(el.rows),/Context fixture/);
c.saved={local_progress_notes_backup:1,character:"Demo Main",mode:"STANDARD",goals:[{title:"Fixture goal",done:true}],log:[],completed:["Soul Wars"],notes:["Fixture note"]};
assert.match(run('importBackup(saved)'),/Restored/);
tab("My Path");assert.match(flatten(el.rows),/Fixture goal/);assert.match(flatten(el.rows),/Fixture note/);
run('active="demo alt"');assert.equal(run('pathList().length'),0);
assert.throws(()=>run('importBackup({...saved,character:"Unavailable"})'),/matching character/);
run('active="demo main"');
tab('Goal Builder');
assert.match(flatten(el.rows),/Quest Cape/);
assert.match(flatten(el.rows),/302 quest points/);
assert.match(flatten(el.rows),/Lunar Diplomacy/);
const model=(expr)=>JSON.parse(run('JSON.stringify('+expr+')'));
assert.deepEqual(model('goalSnapshot(profiles.get(active),"inferno")').steps.map(s=>s.state),['Ready now','Blocked','Blocked']);
assert.deepEqual(model('goalSnapshot({...profiles.get(active),kc:{"tzkal-zuk":1}},"inferno")').steps.map(s=>s.state),['Done','Done','Done']);
assert.deepEqual(model('goalSnapshot({...profiles.get(active),bulk:{6570:1}},"inferno")').steps.map(s=>s.state),['Done','Check in game','Blocked']);
assert.deepEqual(model('goalSnapshot({...profiles.get(active),q:{"Children of the Sun":"NOT_STARTED"}},"quiver")').steps.map(s=>s.state),['Ready now','Blocked','Blocked']);
assert.deepEqual(model('goalSnapshot({...profiles.get(active),q:{"Children of the Sun":"FINISHED"}},"quiver")').steps.map(s=>s.state),['Done','Ready now','Ready now']);
assert.deepEqual(model('goalSnapshot({...profiles.get(active),kc:{"sol heredit":1}},"quiver")').steps.map(s=>s.state),['Done','Done','Done']);
run('bucket(completedManual).set(norm("goal inferno access"),true)');
assert.deepEqual(model('goalSnapshot(profiles.get(active),"inferno")').steps.map(s=>s.state),['Done','Done','Ready now']);
run('active="demo alt"');
assert.deepEqual(model('goalSnapshot(profiles.get(active),"inferno")').steps.map(s=>s.state),['Ready now','Blocked','Blocked']);
tab("Bosses");q("Zulrah");
assert.match(flatten(el.rows),/Tanzanite fang[\s\S]*Not checked/);
assert.match(flatten(el.rows),/0 \/ \d+ collected/);
assert.ok(JSON.parse(portraits).zulrah[1].length>300);
run('active="demo main"');q("Zulrah");
assert.match(flatten(el.rows),/Tanzanite fang\s+Collected/);
const loot=model('bossLoot({name:"Test boss",id:"test boss",slots:[{name:"A",status:"unknown"},{name:"B",status:"missing"},{name:"C",status:"obtained"}],meta:[,,,null,[["D","1/50"]]]})');
assert.deepEqual(loot.map(x=>x.status),['unknown','missing','untracked','obtained']);
el.clear.onclick();assert.equal(el.dashboard.hidden,true);el.demo.onclick();
assert.equal(el.dashboard.hidden,false);assert.equal(el.player.textContent,"Sample adventurer");
assert.match(html,/connect-src 'none'/);assert.doesNotMatch(js,/fetch\(|XMLHttpRequest|new WebSocket/);
console.log('PASS: all 11 tabs; quest groups, shortcut, Wiki links and empty states; KC precedence, modes and raid variants; fixed odds; collection import; wiki dependency graph; per-character isolation; clear and demo; offline dashboard.');

run("store(parse("+JSON.stringify(base)+"))");
const walk=x=>[x,...(x.children??[]).flatMap(walk)];
const find=(k,v)=>walk(el.rows).find(n=>n[k]===v);
tab('My Stats');assert.match(flatten(el.rows),/Total XP/);assert.match(flatten(el.rows),/Account progress/);
q('fishing');assert.match(flatten(el.rows),/Fishing/);assert.doesNotMatch(flatten(el.rows),/Agility/);
tab('Progression');assert.ok(find('textContent','Page 1 of '+run('Math.ceil(routeRows(profiles.get(active)).length/30)')));
find('textContent','Next').click();assert.equal(run('routePage'),2);
q('Lunar Diplomacy');assert.equal(run('routePage'),1);assert.match(flatten(el.rows),/Lunar Diplomacy/);
tab('Collection Log');assert.ok(find('className','card sourceTile'));assert.doesNotMatch(flatten(el.rows),/Tanzanite fang/);
q('Tanzanite fang');assert.match(flatten(el.rows),/Tanzanite fang/);
const selector=find('aria-label','Status for Tanzanite fang');selector.value='missing';selector.change();
assert.equal(run('collectionRows(profiles.get(active)).find(r=>r.id===12922&&r.source==="Zulrah").status'),'missing');
assert.equal(run('combatSource({name:"A Slow Death"})'),'Bryophyta');
assert.equal(run('combatSource({name:"Unrecognized fixture task"})'),'Other / uncategorized');
assert.equal(run('combatCounts([{name:"Test",tier:"Easy",complete:null},{name:"A",tier:"Hard",complete:true}]).points'),3);
el.demo.onclick();tab('Combat achievements');q('Bryophyta');const ca=flatten(el.rows);assert.match(ca,/Bryophyta/);assert.match(ca,/Preparation Is Key/);assert.doesNotMatch(ca,/Barrows Novice/);
const statuses=find('aria-label','Combat status');statuses.value='unknown';statuses.change();assert.match(flatten(el.rows),/Protection from Moss/);assert.doesNotMatch(flatten(el.rows),/Preparation Is Key/);
assert.match(html,/id="embedded-data">null<\/script>/);
console.log('PASS: stats query, progression pagination, collection source browsing and per-slot edits, encounter groups, tier-weighted points, and unknown status.');
run("store(parse("+JSON.stringify(base)+"))");
tab('My Stats');
assert.doesNotMatch(flatten(el.rows),/Quest Cape|Infernal Cape|Quiver/);
tab('Progression');q('Tempoross');
assert.equal(run('pathList().length'),0);
find('textContent','Suggest next goal').click();
assert.match(flatten(el.rows),/Pick your next goal/);
assert.match(flatten(el.rows),/Tempoross/);
assert.equal(run('pathList().length'),0);
find('textContent','Preview steps').click();
assert.match(flatten(el.rows),/Listed requirements met/);
find('textContent','Add to My Path').click();
assert.equal(el['section-title'].textContent,'My Path');
assert.match(flatten(el.rows),/Tempoross/);
tab('Progression');q('Tempoross');find('textContent','Suggest next goal').click();
assert.match(flatten(el.rows),/No recommendations match/);
tab('Progression');q('not a real goal');find('textContent','Suggest next goal').click();
assert.match(flatten(el.rows),/No recommendations match/);
run('active="demo main"');
c.recs=[
 {name:"Lunar Diplomacy",type:"Quest",done:false,a:{known:true,blocked:false,unknown:false,notes:[],checks:[]}},
 {name:"Other ready",type:"Boss",done:false,a:{known:true,blocked:false,unknown:false,notes:[],checks:[]}},
 {name:"Already done",type:"Quest",done:true,a:{known:true,blocked:false,unknown:false,notes:[],checks:[]}},
 {name:"Unknown",type:"Quest",done:false,a:{known:true,blocked:false,unknown:true,notes:[],checks:[]}},
 {name:"Near",type:"Activity",done:false,a:{known:true,blocked:true,unknown:false,notes:[],checks:[{kind:"skill",key:"Fishing",current:40,val:42,ready:false}]}},
 {name:"Too far",type:"Activity",done:false,a:{known:true,blocked:true,unknown:false,notes:[],checks:[{kind:"skill",key:"Fishing",current:40,val:80,ready:false}]}}
];
assert.deepEqual(JSON.parse(run('JSON.stringify(recommendGoals(recs,profiles.get(active),recs).map(x=>x.row.name))')),['Lunar Diplomacy','Other ready','Near']);
assert.match(run('recommendGoals(recs,profiles.get(active),recs).find(x=>x.kind==="near").why'),/Fishing 40 → 42/);
console.log('PASS: recommendations rank current progression, filter out completed/unknown/queued options, show near gates, require choosing before adding, and My Stats omits goals.');
tab('Bosses');
let bossGrid=find('className','bossGrid');
assert.equal(bossGrid.children.length,20);
const [aBoss,bBoss]=bossGrid.children;
aBoss.open=true;aBoss.toggle();bBoss.open=true;bBoss.toggle();
assert.equal(aBoss.open,false);assert.equal(bBoss.open,true);
find('textContent','Next').click();
assert.equal(run('bossPage'),2);
q('Zulrah');
assert.equal(run('bossPage'),1);
bossGrid=find('className','bossGrid');
assert.equal(bossGrid.children.length,1);
assert.equal(bossGrid.children[0].open,true);
assert.match(flatten(bossGrid),/Tanzanite fang/);
assert.ok(walk(bossGrid).some(el=>el.tag==='img'&&el.src.startsWith('data:image/webp;base64,')));
console.log('PASS: compact Bosses grid, one open card, 20-card pages, search reset and auto-expand matching boss.');
const data=JSON.parse(wikiTasks);
const tasks=data.Ardougne.hard.map(([,text],i)=>({text,complete:i<7}));
c.fictionalDiary={...base,character:"Diary Fixture",diary_journal_tasks:{Ardougne:{hard:tasks}}};
run('store(parse(fictionalDiary))');
tab("Diaries");q("Ardougne");
const tier=walk(el.rows).filter(x=>x.className==="diaryTier")[2];
assert.match(flatten(tier),/Read from your in-game journal/);
assert.match(flatten(tier),/7 \/ 12 checked off/);
assert.match(flatten(tier),/Poison Ivy berries/);
assert.doesNotMatch(flatten(tier),/not checked/);
assert.equal(walk(tier).filter(x=>x.tag==="input").length,0);
const doneMarks=region=>walk(region).filter(x=>x.className==="checklistMark"&&x.textContent==="✓").length;
assert.equal(doneMarks(tier),7);
const diaryToggle=(region, label)=>walk(region).find(x=>x.tag==="button"&&x.textContent===label);
assert.equal(diaryToggle(tier,"Hide checked tasks")["aria-pressed"],"false");
diaryToggle(tier,"Hide checked tasks").click();
const currentHard=()=>walk(el.rows).filter(x=>x.className==="diaryTier")[2];
assert.equal(doneMarks(currentHard()),0);
assert.equal(diaryToggle(currentHard(),"Show checked tasks (7)")["aria-pressed"],"true");
diaryToggle(currentHard(),"Show checked tasks (7)").click();
assert.equal(doneMarks(currentHard()),7);
assert.equal(diaryToggle(currentHard(),"Hide checked tasks")["aria-pressed"],"false");
c.incompleteDiary={...c.fictionalDiary,diary_journal_tasks:{Ardougne:{hard:tasks.slice(0,-1)}}};
assert.equal(run('parse(incompleteDiary).dj.size'),0);
c.invalidDiary={...c.fictionalDiary,diary_journal_tasks:{Ardougne:{hard:tasks.map((t,i)=>({...t,text:i===2?tasks[1].text:t.text}))}}};
assert.equal(run('parse(invalidDiary).dj.size'),0);
console.log("PASS: diary journal field renders completed and unfinished native tasks; partial and duplicate data rejected.");
c.missingDiary={...base,character:"No Diary Capture",diary_journal_tasks:{Ardougne:{easy:[]}}};
run('store(parse(missingDiary))');
tab("Diaries");q("Ardougne");
const missingTier=walk(el.rows).filter(x=>x.className==="diaryTier")[2];
assert.match(flatten(missingTier),/Not captured/);
assert.doesNotMatch(flatten(missingTier),/0 \/ 12 checked off/);
console.log("PASS: a missing Hard capture is not labeled as zero tasks completed.");
if(process.argv[2]){
 const desert=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
 c.desertReplay={...base,character:"Desert Replay",diary_tiers_complete:{Desert:{easy:false,medium:false,hard:false,elite:false}},diary_journal_tasks:{Desert:desert}};
 run('store(parse(desertReplay))'); tab("Diaries"); q("Desert");
 const tiers=walk(el.rows).filter(x=>x.className==="diaryTier");
 for (const [i, summary] of ["4 / 11","4 / 12","4 / 10","0 / 6"].entries()){
  assert.ok(flatten(tiers[i]).includes(summary+' checked off'),summary);
 }
 assert.match(flatten(tiers[2]),/Slay a Dust Devil/);
 assert.match(flatten(tiers[2]),/Knock out and pickpocket a Menaphite Thug/);
 assert.match(flatten(tiers[2]),/Requires: 65 Thieving, The Feud/);
 console.log("PASS: the HTML imports the representative Desert replay, displays all four counts, and shows checked tasks and separate requirements by default.");
}

if (fs.existsSync('build/test-fixtures/bank-dashboard.html')) {
  const fixture=fs.readFileSync('build/test-fixtures/bank-dashboard.html','utf8');
  c.bankFixture=JSON.parse(fixture.match(/<script type="application\/json" id="embedded-data">([\s\S]*?)<\/script>/)[1]);
  run('profiles.clear(); store(parse(bankFixture)); paint()');
  tab('Bank');
  assert.match(flatten(el.rows),/Extra item/);
  assert.match(flatten(el.rows),/123,456/);
  q('995');assert.match(flatten(el.rows),/Coins/);assert.doesNotMatch(flatten(el.rows),/Extra item/);
  q('nothing matches');assert.match(flatten(el.rows),/No bank items match/);
  run('store(parse({...bankFixture,character:"Example Alt"})); paint()');
  assert.match(flatten(el.rows),/No bank scan saved/);
  console.log('PASS: Bank tab from a generated HTML, item search and quantities, and character isolation.');
}
