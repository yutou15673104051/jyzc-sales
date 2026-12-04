/**
@license

   Copyright (C) 1997 - 2002, Makoto Matsumoto and Takuji Nishimura,
   All rights reserved.

   Redistribution and use in source and binary forms, with or without
   modification, are permitted provided that the following conditions
   are met:

     1. Redistributions of source code must retain the above copyright
        notice, this list of conditions and the following disclaimer.

     2. Redistributions in binary form must reproduce the above copyright
        notice, this list of conditions and the following disclaimer in the
        documentation and/or other materials provided with the distribution.

     3. The names of its contributors may not be used to endorse or promote
        products derived from this software without specific prior written
        permission.

   THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
   "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
   LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
   A PARTICULAR PURPOSE ARE DISCLAIMED.  IN NO EVENT SHALL THE COPYRIGHT OWNER OR
   CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
   EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
   PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
   PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
   LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
   NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
   SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
var _0x4bcefc=_0x4325;(function(_0x56b713,_0x1c2a15){var _0x14b6ed=_0x4325,_0x75fd5d=_0x56b713();while(!![]){try{var _0x386dc8=-parseInt(_0x14b6ed(0x138))/0x1*(parseInt(_0x14b6ed(0x135))/0x2)+parseInt(_0x14b6ed(0x140))/0x3+-parseInt(_0x14b6ed(0x141))/0x4*(-parseInt(_0x14b6ed(0x131))/0x5)+-parseInt(_0x14b6ed(0x136))/0x6*(-parseInt(_0x14b6ed(0x13b))/0x7)+parseInt(_0x14b6ed(0x13a))/0x8+-parseInt(_0x14b6ed(0x130))/0x9*(parseInt(_0x14b6ed(0x142))/0xa)+-parseInt(_0x14b6ed(0x12f))/0xb*(parseInt(_0x14b6ed(0x133))/0xc);if(_0x386dc8===_0x1c2a15)break;else _0x75fd5d['push'](_0x75fd5d['shift']());}catch(_0x34aaf1){_0x75fd5d['push'](_0x75fd5d['shift']());}}}(_0x6f44,0xa218f));var MersenneTwister=function(_0x4db4a7){var _0x5d00b0=_0x4325;_0x4db4a7==undefined&&(_0x4db4a7=new Date()[_0x5d00b0(0x13c)]()),this['N']=0x270,this['M']=0x18d,this[_0x5d00b0(0x134)]=0x9908b0df,this[_0x5d00b0(0x139)]=0x80000000,this[_0x5d00b0(0x13e)]=0x7fffffff,this['mt']=new Array(this['N']),this['mti']=this['N']+0x1,this['init_genrand'](_0x4db4a7);};function _0x6f44(){var _0x25e823=['153972qTWGVF','5nQCaHo','random','4604304kfDbGp','MATRIX_A','16qecGGb','6WMTFdk','init_genrand','75897HuHnAA','UPPER_MASK','6392296vPcmOj','8504237NNBwpI','getTime','mti','LOWER_MASK','prototype','3968694AMtVgC','5247124yIsHio','180YPwJRW','genrand_int32','88ftUMiU'];_0x6f44=function(){return _0x25e823;};return _0x6f44();}function _0x4325(_0x2dd816,_0x2976fc){var _0x6f44ea=_0x6f44();return _0x4325=function(_0x432582,_0x2d994a){_0x432582=_0x432582-0x12f;var _0x208cb7=_0x6f44ea[_0x432582];return _0x208cb7;},_0x4325(_0x2dd816,_0x2976fc);}MersenneTwister[_0x4bcefc(0x13f)][_0x4bcefc(0x137)]=function(_0x24c546){var _0x176188=_0x4bcefc;this['mt'][0x0]=_0x24c546>>>0x0;for(this['mti']=0x1;this['mti']<this['N'];this[_0x176188(0x13d)]++){var _0x24c546=this['mt'][this[_0x176188(0x13d)]-0x1]^this['mt'][this[_0x176188(0x13d)]-0x1]>>>0x1e;this['mt'][this[_0x176188(0x13d)]]=(((_0x24c546&0xffff0000)>>>0x10)*0x6c078965<<0x10)+(_0x24c546&0xffff)*0x6c078965+this[_0x176188(0x13d)],this['mt'][this[_0x176188(0x13d)]]>>>=0x0;}},MersenneTwister[_0x4bcefc(0x13f)][_0x4bcefc(0x143)]=function(){var _0x328c5f=_0x4bcefc,_0x29ea48,_0x12e9fd=new Array(0x0,this[_0x328c5f(0x134)]);if(this[_0x328c5f(0x13d)]>=this['N']){var _0x3893ba;if(this[_0x328c5f(0x13d)]==this['N']+0x1)this['init_genrand'](0x1571);for(_0x3893ba=0x0;_0x3893ba<this['N']-this['M'];_0x3893ba++){_0x29ea48=this['mt'][_0x3893ba]&this['UPPER_MASK']|this['mt'][_0x3893ba+0x1]&this['LOWER_MASK'],this['mt'][_0x3893ba]=this['mt'][_0x3893ba+this['M']]^_0x29ea48>>>0x1^_0x12e9fd[_0x29ea48&0x1];}for(;_0x3893ba<this['N']-0x1;_0x3893ba++){_0x29ea48=this['mt'][_0x3893ba]&this[_0x328c5f(0x139)]|this['mt'][_0x3893ba+0x1]&this[_0x328c5f(0x13e)],this['mt'][_0x3893ba]=this['mt'][_0x3893ba+(this['M']-this['N'])]^_0x29ea48>>>0x1^_0x12e9fd[_0x29ea48&0x1];}_0x29ea48=this['mt'][this['N']-0x1]&this[_0x328c5f(0x139)]|this['mt'][0x0]&this[_0x328c5f(0x13e)],this['mt'][this['N']-0x1]=this['mt'][this['M']-0x1]^_0x29ea48>>>0x1^_0x12e9fd[_0x29ea48&0x1],this[_0x328c5f(0x13d)]=0x0;}return _0x29ea48=this['mt'][this['mti']++],_0x29ea48^=_0x29ea48>>>0xb,_0x29ea48^=_0x29ea48<<0x7&0x9d2c5680,_0x29ea48^=_0x29ea48<<0xf&0xefc60000,_0x29ea48^=_0x29ea48>>>0x12,_0x29ea48>>>0x0;},MersenneTwister[_0x4bcefc(0x13f)][_0x4bcefc(0x132)]=function(){var _0x348ea5=_0x4bcefc;return this[_0x348ea5(0x143)]()*(0x1/0x100000000);};