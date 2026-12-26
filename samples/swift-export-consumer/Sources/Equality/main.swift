import Kiban

let a = "NL91ABNA0417164300".toIbanOrNull()!
let b = "NL91 ABNA 0417 1643 00".toIbanOrNull()!
let c = "BE68539007547034".toIbanOrNull()!
print("a == b: \(a == b)")
print("c < a: \(c < a)")
print("set of a, b: \(Set([a, b]).count)")
print("description: \(a)")
