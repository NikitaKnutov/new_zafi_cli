Vue.component('timer', {
    template: `
    <div class="panel panel-bordered"
      v-if="visible"
      v-bind:class="{ 'panel-primary' : !expired, 'panel-danger' : expired }">
        <div class="panel-heading">
            <h6 class="panel-title"><i class="icon-watch position-left"></i>
             {{ message }}
             </h6>
            <a class="heading-elements-toggle"><i class="icon-more"></i></a>
        </div>
        <div class="panel-body">
            <ul class="timer mb-10">
                <li>
                    {{ days }} <span>{{ wordString.day }}</span>
                </li>
                <li class="dots">:</li>
                <li>
                    {{ hours }} <span>{{ wordString.hours }}</span>
                </li>
                <li class="dots">:</li>
                <li>
                    {{ minutes }} <span>{{ wordString.minutes }}</span>
                </li>
                <li class="dots">:</li>
                <li>
                    {{ seconds }} <span>{{ wordString.seconds }}</span>
                </li>
            </ul>
        </div>
    </div>
  `,
    props: ['title'],
    data: function () {
        return {
            wordString: {
                day: "Дней",
                hours: "Часа",
                minutes: "Минут",
                seconds: "Секунд",
                expired: "Просрочено",
                upcoming: "До конца истечения срока"
            },
            interval: null,
            expired: false,
            days: "",
            minutes: "",
            hours: "",
            seconds: "",
            message: "",
            ttl: null,
            visible: false
        };
    },
    mounted() {
        if (this.title) {
            this.wordString.expired = this.title + " - " + this.wordString.expired;
            this.wordString.upcoming = this.title + " - " + this.wordString.upcoming;
        }
    },
    methods: {
        block: function () {
            $(this.$el).block({
                message: '<i class="icon-spinner2 spinner"></i>',
                overlayCSS: {
                    backgroundColor: '#fff',
                    opacity: 0.8,
                    cursor: 'wait',
                    'box-shadow': '0 0 0 1px #ddd'
                },
                css: {
                    border: 0,
                    padding: 0,
                    backgroundColor: 'none'
                }
            });
        },
        unblock: function () {
            $(this.$el).unblock();
        },
        expire: function (ttl) {
            clearInterval(this.interval);

            if (!ttl || isNaN(ttl)) {
                this.visible = false;
                return;
            }

            this.visible = true;
            this.ttl = ttl;

            this.timerCount(ttl);
            this.interval = setInterval(() => {
                this.timerCount(--this.ttl);
            }, 1000);
        },
        timerCount: function (ttl) {
            if (ttl < 0) {
                this.message = this.wordString.expired;
                this.expired = true;
            } else {
                this.message = this.wordString.upcoming;
                this.expired = false;
            }

            // Time calculations for days, hours, minutes and seconds
            this.days = Math.floor(Math.abs(ttl / (60 * 60 * 24)));
            this.hours = Math.floor(Math.abs((ttl % (60 * 60 * 24)) / (60 * 60)));
            this.minutes = Math.floor(Math.abs((ttl % (60 * 60)) / (60)));
            this.seconds = Math.floor(Math.abs(ttl % 60));
        }

    }
});