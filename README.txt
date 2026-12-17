Recruits Water Gear (NeoForge 1.21.1)  [modId rwg]

ชุดที่ตรวจ (ID ไอเทมของ Create ตามที่ระบุ):
  ถังอากาศ (อก): create:copper_backtank หรือ create:netherite_backtank
  ชุดทองแดง   : create:copper_diving_helmet + create:copper_diving_boots        -> โหมด SWIM
  ชุดเนเธอไรต์ : create:netherite_diving_helmet + create:netherite_diving_boots   -> โหมด SEABED
  (ต้องมีถังอากาศ + หมวกและรองเท้า "ชุดเดียวกัน" ครบ ถ้าไม่ครบ/ผสมชุด จะไม่มีผล)

โหมด SWIM = ว่ายน้ำแบบผู้เล่น
  - หายใจใต้น้ำได้ ไม่จม
  - ว่ายตามเส้นทางแบบ 3 มิติ ลอยขึ้น/ดำลงตามโหนดของเส้นทาง ท่าว่ายน้ำ (sprint-swim) ความเร็วแบบผู้เล่น
  - ไม่โดนดันให้ลอยขึ้นผิวน้ำอัตโนมัติ (บล็อก RecruitFloatGoal) จะดำลงลึกตามคุณได้
โหมด SEABED = เดินใต้น้ำด้วย pathfinding แบบบนบก
  - หายใจใต้น้ำได้ ไม่ลอย จมลงพื้น (seabedSinkSpeed) แล้วเดินตามเส้นทางด้วยความเร็วแบบบนบก (seabedWalkFactor)
ทั้งสองโหมด: ตัวหาทางของ Recruits ถูกปรับให้มองน้ำเป็นพื้นที่เดินได้ และเริ่มเส้นทางจากตำแหน่งจริงใต้น้ำ (pathingTweak)

หมายเหตุ: อากาศเติมให้เต็มโดยมอดนี้ ไม่ได้หักอากาศในถังของ Create ถ้า Create ทำงานกับ recruit ได้อยู่แล้วก็ใช้ร่วมกันได้
ตั้งค่า: config/rwg-common.toml (enableSwim, enableSeabedWalk, breatheUnderwater, pathingTweak, seabedSinkSpeed, seabedWalkFactor)
ต้องมี: Recruits 1.15.2+   (Create เป็นตัวเลือก มอดนี้อ้างแค่ ID ไอเทม)
Build: push ขึ้น GitHub แล้วดูแท็บ Actions -> Artifacts   ยังไม่ได้ compile/ทดสอบในเกม
ถ้าไม่ทำงาน: ดู latest.log (ข้อความ mixin ของ rwg ล้มเหลว) หรือปิดแต่ละส่วนใน config
