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
const el={'embedded-data':{textContent:JSON.stringify(base)},'game-catalog':{textContent:catalog}};
const document={getElementById:id=>el[id]??(el[id]=new Element()),createElement:tag=>new Element(tag),addEventListener(){}};
const c=vm.createContext({document,Intl,console});const run=x=>vm.runInContext(x,c);
run(js);
const tab=name=>el.nav.children.find(n=>n.textContent===name).click();
const flatten=x=>[x.textContent,...(x.children??[]).flatMap(flatten)].join('\n');
const q=term=>{el.query.value=term;el.query.oninput();};
assert.equal(el.metrics.children[0].children[0].textContent,"302");
for(const t of ['Overview','Progression','Quests','Diaries','Skills','Combat achievements','Bosses','Collection Log','My Path','Compare']){tab(t);assert.ok(el.rows.children.length>0,t);}
tab('Quests');el.filter.value='remaining';el.filter.onchange();
const groupLabels=()=>el.rows.children.filter(n=>n.className==='quest-group').map(n=>n.children[0].textContent);
assert.deepEqual(groupLabels(),['In progress (1)','Not started (4)']);
assert.match(flatten(el.rows),/5 unfinished • 1 in progress • 4 not started • 1 complete/);
assert.doesNotMatch(flatten(el.rows),/The Fremennik Trials/);
assert.match(flatten(el.rows),/Lunar Diplomacy/);
assert.equal(el.rows.children[1].children[1].children[0].href,'https://oldschool.runescape.wiki/w/Special:Search?search=Lunar%20Diplomacy');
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
el.clear.onclick();assert.equal(el.dashboard.hidden,true);el.demo.onclick();
assert.equal(el.dashboard.hidden,false);assert.equal(el.player.textContent,"Sample adventurer");
assert.match(html,/connect-src 'none'/);assert.doesNotMatch(js,/fetch\(|XMLHttpRequest|new WebSocket/);
console.log('PASS: all 10 tabs; quest groups, shortcut, Wiki links and empty states; KC precedence, modes and raid variants; fixed odds; collection import; wiki dependency graph; per-character isolation; clear and demo; offline dashboard.');
